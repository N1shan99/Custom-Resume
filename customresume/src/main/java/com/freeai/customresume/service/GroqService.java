package com.freeai.customresume.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GroqService {

    private final WebClient webClient;

    @Value("${groq.api-key}")
    private String apiKey;

    private final String url =
            "https://api.groq.com/openai/v1/chat/completions";

    public String generateSectionPatches(
            String sectionName,
            String sectionContent,
            String jobDesc
    ) throws Exception {

        String prompt = """
                You are a STRICT LaTeX resume section optimizer.

                ABSOLUTE RULES:
                1. Do NOT repeat existing words.
                2. Do NOT duplicate any technology already present.
                3. Do NOT add commentary inside text.
                4. Do NOT explain anything.
                5. If change results in duplicate content → return [].
                6. Only modify text if it meaningfully improves alignment with job description.
                7. Preserve exact original text in "before".
                8. Return ONLY valid JSON array.
                9. No markdown.
                10. Only modify if it results in a REAL improvement in relevance to job description.
                11. If modification is made → set "modify" to true, else false.
                12. If modification is made → "after" should contain the improved text, else it should be identical to "before".
                13. If modification is made → "before" should contain the exact original text, else it should be identical to "after".
                14. Only Give 5 suggestions at most and it should be a JSON array of objects with "before", "after", and "modify" fields as described above.
                15. The given suggestions should be strictly based on the job description and should only be made if they meaningfully improve the relevance of the resume section to the job description.
                16. The suggestion in after should be easily replaceable with the original text in before without causing any grammatical and latex structural issues in the section. If the suggestion causes grammatical and latex structural issues, it should not be made.
                16. If no REAL improvement → return [].

                Return format strictly:

                [
                  {
                    "before": "exact original text",
                    "after": "improved text",
                    "modify": true
                  }
                ]

                Section Name:
                %s

                Current Section:
                %s

                Job Description:
                %s
                """.formatted(sectionName, sectionContent, jobDesc);

        Map<String, Object> body = Map.of(
                "model", "llama-3.1-8b-instant",
                "messages", List.of(
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.2
        );

        String response = webClient.post()
                .uri(url)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response);

        String content = root
                .path("choices")
                .get(0)
                .path("message")
                .path("content")
                .asText();

        return content
                .replace("```json", "")
                .replace("```", "")
                .trim();
    }
}