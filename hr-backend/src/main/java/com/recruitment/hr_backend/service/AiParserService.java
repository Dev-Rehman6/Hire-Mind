package com.recruitment.hr_backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class AiParserService {

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.api.url}")
    private String apiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Known tech skills for fallback detection
    private static final String[] KNOWN_SKILLS = {
        "java", "spring", "spring boot", "python", "javascript", "typescript",
        "react", "angular", "vue", "node", "nodejs", "mongodb", "mysql",
        "postgresql", "docker", "kubernetes", "aws", "git", "html", "css",
        "rest", "api", "sql", "kotlin", "flutter", "android", "ios", "swift",
        "c++", "c#", ".net", "php", "laravel", "django", "flask", "redis",
        "kafka", "rabbitmq", "microservices", "linux", "maven", "gradle"
    };

    public JsonNode parseCv(String cvText, String jobTitle, String jobLevel, String jobDescription) {
        // Try Gemini first
        if (!apiKey.startsWith("your_") && apiKey.length() > 20) {
            JsonNode result = callGemini(cvText, jobTitle, jobLevel, jobDescription);
            if (result != null) return result;
        } else {
            log.warn("Gemini API key not configured. Using fallback parser.");
        }

        // Fallback: regex-based parsing
        log.info("Using fallback CV parser...");
        return fallbackParse(cvText, jobTitle, jobLevel);
    }

    // ── Gemini Call ────────────────────────────────────────────

    private JsonNode callGemini(String cvText, String jobTitle, String jobLevel, String jobDescription) {
        try (CloseableHttpClient client = HttpClients.createDefault()) {

            String prompt = buildPrompt(cvText, jobTitle, jobLevel, jobDescription);
            String requestBody = """
                {
                  "contents": [{"parts": [{"text": "%s"}]}],
                  "generationConfig": {"responseMimeType": "application/json"}
                }
                """.formatted(escapeJson(prompt));

            HttpPost post = new HttpPost(apiUrl + "?key=" + apiKey);
            post.setHeader("Content-Type", "application/json");
            post.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));

            try (var response = client.execute(post)) {
                InputStream is = response.getEntity().getContent();
                String responseStr = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                log.debug("Gemini response (first 300 chars): {}",
                    responseStr.substring(0, Math.min(300, responseStr.length())));

                JsonNode root = objectMapper.readTree(responseStr);

                if (root.has("error")) {
                    log.error("Gemini API error: {}", root.path("error").path("message").asText());
                    return null;
                }

                JsonNode candidates = root.path("candidates");
                if (!candidates.isArray() || candidates.isEmpty()) return null;

                String jsonText = candidates.get(0)
                        .path("content").path("parts").get(0)
                        .path("text").asText();

                jsonText = jsonText.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
                log.info("Gemini parsing successful.");
                return objectMapper.readTree(jsonText);
            }

        } catch (Exception e) {
            log.error("Gemini call failed: {}", e.getMessage());
            return null;
        }
    }

    // ── Fallback Parser ────────────────────────────────────────

    private JsonNode fallbackParse(String cvText, String jobTitle, String jobLevel) {
        ObjectNode result = objectMapper.createObjectNode();

        // Extract email
        String email = extractEmail(cvText);
        result.put("email", email);

        // Extract name (first line that looks like a name)
        String name = extractName(cvText);
        result.put("name", name);

        // Extract skills
        ArrayNode skillsArray = objectMapper.createArrayNode();
        String cvLower = cvText.toLowerCase();
        for (String skill : KNOWN_SKILLS) {
            if (cvLower.contains(skill)) {
                skillsArray.add(capitalize(skill));
            }
        }
        result.set("skills", skillsArray);

        // Basic fit score based on skill keyword matches
        int skillMatches = skillsArray.size();
        int fitScore = Math.min(90, 30 + (skillMatches * 8));
        result.put("fitScore", fitScore);
        result.put("aiComments",
            "Auto-parsed (Gemini unavailable). Found " + skillMatches +
            " matching skills. Configure Gemini API key for accurate scoring.");

        log.info("Fallback parse complete — name: {}, email: {}, skills: {}, fitScore: {}",
                name, email, skillMatches, fitScore);
        return result;
    }

    private String extractEmail(String text) {
        Pattern p = Pattern.compile("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}");
        Matcher m = p.matcher(text);
        return m.find() ? m.group() : "unknown@email.com";
    }

    private String extractName(String text) {
        // Try first non-empty line that has 2-4 words and no special chars
        String[] lines = text.split("\\n");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] words = line.split("\\s+");
            if (words.length >= 2 && words.length <= 4 &&
                line.matches("[A-Za-z .'-]+")) {
                return line;
            }
        }
        return "Unknown Candidate";
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ── Prompt Builder ─────────────────────────────────────────

    private String buildPrompt(String cvText, String jobTitle, String jobLevel, String jobDescription) {
        // Limit CV text to avoid token limits
        String trimmedCv = cvText.length() > 3000 ? cvText.substring(0, 3000) : cvText;
        return """
            You are an HR AI assistant. Analyze the following CV and score it for the job.

            JOB TITLE: %s
            JOB LEVEL: %s
            JOB DESCRIPTION: %s

            CV TEXT:
            %s

            Return ONLY a valid JSON object (no markdown, no explanation):
            {
              "name": "Candidate full name from CV",
              "email": "candidate email from CV",
              "skills": ["skill1", "skill2"],
              "fitScore": 75,
              "aiComments": "One sentence summary of why this score was given"
            }

            fitScore: integer 0-100 matching CV to job requirements.
            If email not found use "unknown@email.com".
            If name not found use "Unknown Candidate".
            """.formatted(jobTitle, jobLevel, jobDescription, trimmedCv);
    }

    private String escapeJson(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
