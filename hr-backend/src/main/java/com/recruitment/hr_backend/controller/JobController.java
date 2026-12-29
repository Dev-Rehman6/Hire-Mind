package com.recruitment.hr_backend.controller;

import com.recruitment.hr_backend.model.Job;
import com.recruitment.hr_backend.repository.JobRepository;
import com.recruitment.hr_backend.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class JobController {

    private final JobService jobService;
    private final JobRepository jobRepository;

    @PostMapping("/jobs")
    public ResponseEntity<Job> createJob(@RequestBody Job job) {
        return ResponseEntity.ok(jobService.createJob(job));
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<Job>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable String id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable String id) {
        jobService.deleteJob(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/indeed/feed.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String getIndeedXmlFeed() {
        List<Job> openJobs = jobRepository.findByStatus("OPEN");
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
           .append("<source>\n")
           .append("  <publisher>HR AI Recruitment</publisher>\n");

        for (Job job : openJobs) {
            xml.append("  <job>\n")
               .append("    <title><![CDATA[").append(job.getTitle()).append("]]></title>\n")
               .append("    <date><![CDATA[").append(job.getCreatedAt()).append("]]></date>\n")
               .append("    <referencenumber>").append(job.getId()).append("</referencenumber>\n")
               .append("    <location><![CDATA[").append(job.getLocation()).append("]]></location>\n")
               .append("    <experience><![CDATA[").append(job.getLevel()).append("]]></experience>\n")
               .append("    <department><![CDATA[").append(nullSafe(job.getDepartment())).append("]]></department>\n")
               .append("    <description><![CDATA[").append(job.getDescription()).append("]]></description>\n")
               .append("  </job>\n");
        }
        xml.append("</source>");
        return xml.toString();
    }

    private String nullSafe(String s) {
        return s != null ? s : "";
    }
}
