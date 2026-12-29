package com.recruitment.hr_backend.service;

import com.recruitment.hr_backend.model.Application;
import com.recruitment.hr_backend.model.Schedule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailSenderService {

    private final JavaMailSender mailSender;

    @Value("${company.name}")
    private String companyName;

    @Value("${company.email}")
    private String companyEmail;

    private static final DateTimeFormatter SLOT_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d yyyy 'at' hh:mm a");

    // ── Interview Scheduled Email ──────────────────────────────
    public void sendInterviewScheduledEmail(Application app, Schedule schedule) {
        String slotStr = schedule.getInterviewSlot() != null
                ? schedule.getInterviewSlot().format(SLOT_FORMAT)
                : "To be confirmed";

        String html = """
            <div style="font-family:Arial,sans-serif;max-width:600px;margin:0 auto;background:#f8fafc;padding:20px;">
              <div style="background:#6366f1;padding:28px;border-radius:12px 12px 0 0;text-align:center;">
                <h1 style="color:#fff;margin:0;font-size:24px;">🎉 Interview Scheduled!</h1>
              </div>
              <div style="background:#fff;padding:32px;border-radius:0 0 12px 12px;box-shadow:0 4px 12px rgba(0,0,0,0.08);">
                <p style="font-size:16px;color:#374151;">Dear <strong>%s</strong>,</p>
                <p style="color:#4b5563;">Congratulations! Your CV has been reviewed and we are pleased to invite you for an interview.</p>

                <div style="background:#ede9fe;border-left:4px solid #6366f1;padding:16px 20px;border-radius:8px;margin:20px 0;">
                  <p style="margin:0 0 8px;color:#5b21b6;font-weight:bold;">📋 Position Applied For</p>
                  <p style="margin:0;color:#374151;font-size:16px;"><strong>%s</strong> (%s)</p>
                </div>

                <div style="background:#f0fdf4;border-left:4px solid #10b981;padding:16px 20px;border-radius:8px;margin:20px 0;">
                  <p style="margin:0 0 8px;color:#065f46;font-weight:bold;">📅 Interview Details</p>
                  <p style="margin:0;color:#374151;font-size:16px;"><strong>%s</strong></p>
                  <p style="margin:6px 0 0;color:#6b7280;font-size:13px;">Mode: Online (link will be shared)</p>
                </div>

                <div style="background:#fefce8;border-left:4px solid #f59e0b;padding:14px 20px;border-radius:8px;margin:20px 0;">
                  <p style="margin:0;color:#92400e;font-size:13px;">
                    📌 <strong>Your CV Score: %d/100</strong> — Your profile matched our requirements well.
                  </p>
                </div>

                <p style="color:#4b5563;">Please confirm your availability by replying to this email. If you need to reschedule, contact us at least 24 hours before the interview.</p>

                <p style="color:#4b5563;margin-top:28px;">Best regards,<br>
                <strong>%s HR Team</strong><br>
                <a href="mailto:%s" style="color:#6366f1;">%s</a></p>
              </div>
            </div>
            """.formatted(
                app.getCandidateName(),
                app.getJob().getTitle(), app.getJob().getLevel(),
                slotStr,
                app.getFitScore(),
                companyName, companyEmail, companyEmail
        );

        sendEmail(app.getEmail(),
                "Interview Scheduled — " + app.getJob().getTitle() + " | " + companyName,
                html);
    }

    // ── Rejection Email ────────────────────────────────────────
    public void sendRejectionEmail(Application app) {
        String html = """
            <div style="font-family:Arial,sans-serif;max-width:600px;margin:0 auto;background:#f8fafc;padding:20px;">
              <div style="background:#64748b;padding:28px;border-radius:12px 12px 0 0;text-align:center;">
                <h1 style="color:#fff;margin:0;font-size:22px;">Application Update</h1>
              </div>
              <div style="background:#fff;padding:32px;border-radius:0 0 12px 12px;box-shadow:0 4px 12px rgba(0,0,0,0.08);">
                <p style="font-size:16px;color:#374151;">Dear <strong>%s</strong>,</p>
                <p style="color:#4b5563;">Thank you for taking the time to apply for the <strong>%s (%s)</strong> position at <strong>%s</strong>.</p>
                <p style="color:#4b5563;">After carefully reviewing your application, we regret to inform you that we will not be moving forward with your candidacy at this time.</p>

                <div style="background:#fef2f2;border-left:4px solid #ef4444;padding:16px 20px;border-radius:8px;margin:20px 0;">
                  <p style="margin:0;color:#991b1b;font-size:14px;">
                    We received many strong applications and had to make some difficult decisions.
                    This does not reflect negatively on your skills or experience.
                  </p>
                </div>

                <p style="color:#4b5563;">We encourage you to:</p>
                <ul style="color:#4b5563;line-height:1.8;">
                  <li>Continue developing your skills</li>
                  <li>Apply for future openings that match your profile</li>
                  <li>Keep an eye on our job postings</li>
                </ul>

                <p style="color:#4b5563;">We wish you the very best in your job search.</p>

                <p style="color:#4b5563;margin-top:28px;">Kind regards,<br>
                <strong>%s HR Team</strong><br>
                <a href="mailto:%s" style="color:#6366f1;">%s</a></p>
              </div>
            </div>
            """.formatted(
                app.getCandidateName(),
                app.getJob().getTitle(), app.getJob().getLevel(),
                companyName,
                companyName, companyEmail, companyEmail
        );

        sendEmail(app.getEmail(),
                "Application Update — " + app.getJob().getTitle() + " | " + companyName,
                html);
    }

    // ── Manual Schedule Confirmation ───────────────────────────
    public void sendManualScheduleEmail(Application app, Schedule schedule) {
        // Same as auto-schedule email
        sendInterviewScheduledEmail(app, schedule);
    }

    // ── Status Update: Selected ────────────────────────────────
    public void sendSelectionEmail(Application app) {
        String html = """
            <div style="font-family:Arial,sans-serif;max-width:600px;margin:0 auto;background:#f8fafc;padding:20px;">
              <div style="background:#10b981;padding:28px;border-radius:12px 12px 0 0;text-align:center;">
                <h1 style="color:#fff;margin:0;font-size:24px;">🎊 Congratulations! You're Selected!</h1>
              </div>
              <div style="background:#fff;padding:32px;border-radius:0 0 12px 12px;box-shadow:0 4px 12px rgba(0,0,0,0.08);">
                <p style="font-size:16px;color:#374151;">Dear <strong>%s</strong>,</p>
                <p style="color:#4b5563;">We are thrilled to inform you that you have been <strong>selected</strong> for the position of <strong>%s (%s)</strong> at <strong>%s</strong>!</p>

                <div style="background:#f0fdf4;border-left:4px solid #10b981;padding:16px 20px;border-radius:8px;margin:20px 0;">
                  <p style="margin:0;color:#065f46;">Our HR team will reach out to you shortly with the next steps, including offer letter and onboarding details.</p>
                </div>

                <p style="color:#4b5563;">Welcome to the team! 🎉</p>

                <p style="color:#4b5563;margin-top:28px;">Best regards,<br>
                <strong>%s HR Team</strong><br>
                <a href="mailto:%s" style="color:#6366f1;">%s</a></p>
              </div>
            </div>
            """.formatted(
                app.getCandidateName(),
                app.getJob().getTitle(), app.getJob().getLevel(),
                companyName, companyName, companyEmail, companyEmail
        );

        sendEmail(app.getEmail(),
                "🎊 You're Selected! — " + app.getJob().getTitle() + " | " + companyName,
                html);
    }

    // ── Core send method ───────────────────────────────────────
    private void sendEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(companyEmail, companyName + " HR");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("Email sent to: {} | Subject: {}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
