package com.recruitment.hr_backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.recruitment.hr_backend.model.Application;
import com.recruitment.hr_backend.model.Job;
import com.recruitment.hr_backend.model.Schedule;
import com.recruitment.hr_backend.repository.ApplicationRepository;
import com.recruitment.hr_backend.repository.JobRepository;
import com.recruitment.hr_backend.repository.ScheduleRepository;
import jakarta.mail.*;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.search.FlagTerm;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailCvParserService {

    @Value("${mail.imap.host}")
    private String imapHost;

    @Value("${mail.imap.port}")
    private String imapPort;

    @Value("${mail.imap.username}")
    private String imapUser;

    @Value("${mail.imap.password}")
    private String imapPassword;

    @Value("${scheduler.email.enabled:false}")
    private boolean schedulerEnabled;

    @Value("${scheduler.fitscore.threshold:50}")
    private int fitScoreThreshold;

    private final JobRepository           jobRepository;
    private final ApplicationRepository   applicationRepository;
    private final ScheduleRepository      scheduleRepository;
    private final AiParserService         aiParserService;
    private final GoogleSheetsService     googleSheetsService;
    private final EmailSenderService      emailSenderService;

    // ── Scheduler: every 5 minutes ────────────────────────────
    @Scheduled(fixedRateString = "300000")
    public void fetchAndParseEmails() {
        if (!schedulerEnabled) {
            log.info("Email scheduler disabled.");
            return;
        }

        log.info("========== Email CV Parser Started ==========");
        Store store = null;
        Folder inbox = null;

        try {
            log.info("Connecting to mailbox: {}", imapUser);
            store = connectToMailbox();
            log.info("Connected successfully.");

            inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);

            Message[] unread = inbox.search(new FlagTerm(new Flags(Flags.Flag.SEEN), false));
            log.info("Unread emails: {}", unread.length);

            if (unread.length == 0) {
                log.info("No unread emails.");
                return;
            }

            List<Job> openJobs = jobRepository.findByStatus("OPEN");
            log.info("Open jobs: {}", openJobs.size());

            if (openJobs.isEmpty()) {
                log.warn("No OPEN jobs found.");
                return;
            }

            for (Message message : unread) {
                try {
                    String subject = message.getSubject();
                    log.info("Processing: subject='{}' from='{}'", subject, message.getFrom()[0]);
                    Job targetJob = matchJobToEmail(subject, openJobs);
                    log.info("Matched job: '{}'", targetJob.getTitle());
                    processEmail(message, targetJob);
                    message.setFlag(Flags.Flag.SEEN, true);
                } catch (Exception e) {
                    log.error("Error on email '{}': {}", message.getSubject(), e.getMessage(), e);
                }
            }

        } catch (Exception e) {
            log.error("Email fetch failed: {}", e.getMessage(), e);
        } finally {
            try { if (inbox != null && inbox.isOpen()) inbox.close(false); } catch (Exception ignored) {}
            try { if (store != null) store.close(); } catch (Exception ignored) {}
            log.info("========== Email CV Parser Finished ==========");
        }
    }

    // ── Process single email ───────────────────────────────────
    private void processEmail(Message message, Job job) throws Exception {
        String cvText = extractAttachmentText(message);

        if (cvText == null || cvText.isBlank()) {
            log.warn("No PDF/DOCX attachment in: '{}'", message.getSubject());
            return;
        }

        log.info("CV extracted ({} chars). Sending to AI...", cvText.length());

        JsonNode parsed = aiParserService.parseCv(
                cvText, job.getTitle(), job.getLevel(), job.getDescription());

        if (parsed == null) {
            log.error("AI parsing failed for: '{}'", message.getSubject());
            return;
        }

        String name     = parsed.path("name").asText("Unknown Candidate");
        String email    = parsed.path("email").asText("unknown@email.com");
        int    fitScore = parsed.path("fitScore").asInt(0);
        String comments = parsed.path("aiComments").asText("");

        StringBuilder skills = new StringBuilder();
        parsed.path("skills").forEach(s -> skills.append(s.asText()).append(", "));

        log.info("AI Result — Name: {}, Email: {}, FitScore: {}", name, email, fitScore);

        // Duplicate check
        if (applicationRepository.existsByEmailAndJobId(email, job.getId())) {
            log.info("Duplicate: {} already applied for '{}'", email, job.getTitle());
            return;
        }

        // Save application
        Application app = new Application();
        app.setJob(job);
        app.setCandidateName(name);
        app.setEmail(email);
        app.setSkills(skills.toString().replaceAll(", $", ""));
        app.setFitScore(fitScore);
        app.setAiComments(comments);
        app.setStatus(Application.Status.APPLIED);
        app = applicationRepository.save(app);
        log.info("Application saved. ID: {}", app.getId());

        // ── Decision based on threshold ────────────────────────
        if (fitScore >= fitScoreThreshold) {
            log.info("FitScore {} >= threshold {}. Scheduling interview...", fitScore, fitScoreThreshold);
            autoSchedule(app);
        } else {
            log.info("FitScore {} < threshold {}. Sending rejection email.", fitScore, fitScoreThreshold);
            app.setStatus(Application.Status.REJECTED);
            applicationRepository.save(app);
            emailSenderService.sendRejectionEmail(app);
        }
    }

    // ── Auto schedule if free slot available ──────────────────
    public void autoSchedule(Application app) {
        Optional<Schedule> freeSlot = scheduleRepository
                .findFirstByIsBookedFalseOrderByInterviewSlotAsc();

        if (freeSlot.isEmpty()) {
            log.warn("No free slots for {}. Saving as APPLIED only.", app.getCandidateName());
            // Still show on dashboard but no slot assigned
            return;
        }

        Schedule slot = freeSlot.get();
        slot.setApplication(app);
        slot.setIsBooked(true);
        scheduleRepository.save(slot);

        app.setStatus(Application.Status.SCHEDULED);
        applicationRepository.save(app);

        // Push to Google Sheets
        String sheetRowId = googleSheetsService.appendCandidate(app);
        if (sheetRowId != null) {
            slot.setSheetRowId(sheetRowId);
            scheduleRepository.save(slot);
        }

        // Send interview scheduled email
        emailSenderService.sendInterviewScheduledEmail(app, slot);
        log.info("Scheduled & emailed: {} at {}", app.getCandidateName(), slot.getInterviewSlot());
    }

    // ── Job matching by subject ────────────────────────────────
    private Job matchJobToEmail(String subject, List<Job> openJobs) {
        if (subject == null) return openJobs.get(0);
        String subjectLower = subject.toLowerCase();
        for (Job job : openJobs) {
            String[] words = job.getTitle().toLowerCase().split("\\s+");
            for (String word : words) {
                if (word.length() > 3 && subjectLower.contains(word)) return job;
            }
        }
        return openJobs.get(0);
    }

    // ── PDF / DOCX extraction ──────────────────────────────────
    private String extractAttachmentText(Message message) throws Exception {
        Object content = message.getContent();
        if (content instanceof String text) return null; // plain text, not CV
        if (content instanceof Multipart mp) {
            for (int i = 0; i < mp.getCount(); i++) {
                String text = extractFromPart(mp.getBodyPart(i));
                if (text != null) return text;
            }
        }
        return null;
    }

    private String extractFromPart(BodyPart part) throws Exception {
        String disposition = part.getDisposition();
        String fileName    = part.getFileName();

        if (Part.ATTACHMENT.equalsIgnoreCase(disposition) && fileName != null) {
            String nameLower = fileName.toLowerCase();
            try (InputStream is = part.getInputStream()) {
                if (nameLower.endsWith(".pdf"))  return extractPdf(is);
                if (nameLower.endsWith(".docx")) return extractDocx(is);
            }
        }
        if (part.getContent() instanceof MimeMultipart nested) {
            for (int i = 0; i < nested.getCount(); i++) {
                String text = extractFromPart(nested.getBodyPart(i));
                if (text != null) return text;
            }
        }
        return null;
    }

    private String extractPdf(InputStream is) throws Exception {
        try (PDDocument doc = Loader.loadPDF(is.readAllBytes())) {
            return new PDFTextStripper().getText(doc);
        }
    }

    private String extractDocx(InputStream is) throws Exception {
        try (XWPFDocument doc = new XWPFDocument(is)) {
            StringBuilder sb = new StringBuilder();
            for (XWPFParagraph p : doc.getParagraphs()) sb.append(p.getText()).append("\n");
            return sb.toString();
        }
    }

    private Store connectToMailbox() throws Exception {
        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");
        props.put("mail.imaps.host", imapHost);
        props.put("mail.imaps.port", imapPort);
        props.put("mail.imaps.ssl.enable", "true");
        Session session = Session.getInstance(props);
        Store store = session.getStore("imaps");
        store.connect(imapHost, imapUser, imapPassword);
        return store;
    }
}
