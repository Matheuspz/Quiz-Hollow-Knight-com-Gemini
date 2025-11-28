package br.edu.univille.poo.ai.service;

import br.edu.univille.poo.ai.config.GeminiAPI;
import br.edu.univille.poo.ai.dto.Question;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuizService {

    private final RestTemplateBuilder restTemplateBuilder;
    private final GeminiAPI geminiAPI;

    public QuizService(RestTemplateBuilder restTemplateBuilder, GeminiAPI geminiAPI) {
        this.restTemplateBuilder = restTemplateBuilder;
        this.geminiAPI = geminiAPI;
    }

    public List<Question> generateQuiz() {
        try {
            RestTemplate rest = restTemplateBuilder.build();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-goog-api-key", geminiAPI.getKey());

            String body = """
                    {
                      "contents": [
                        {
                          "parts": [
                            {
                              "text": "%PROMPT%"
                            }
                          ]
                        }
                      ]
                    }
                    """;

            String prompt = buildPrompt();
            body = body.replace("%PROMPT%", escapeJsonString(prompt));

            HttpEntity<String> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = rest.exchange(
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent",
                    HttpMethod.POST,
                    request,
                    String.class
            );

            String json = response.getBody();
            if (json == null) {
                return new ArrayList<>();
            }

            ObjectMapper mapper = new ObjectMapper();
            String text = mapper.readTree(json)
                    .path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text")
                    .asText();


            String cleanJson = text
                    .replace("```json", "")
                    .replace("```", "")
                    .trim();

            int firstBracket = cleanJson.indexOf('[');
            int lastBracket = cleanJson.lastIndexOf(']');
            if (firstBracket >= 0 && lastBracket > firstBracket) {
                cleanJson = cleanJson.substring(firstBracket, lastBracket + 1);
            }

            List<Question> questions = mapper.readValue(
                    cleanJson,
                    new TypeReference<List<Question>>() {}
            );

            List<Question> validated = new ArrayList<>();
            for (Question q : questions) {
                if (q == null) continue;
                if (q.alternatives() == null) continue;
                if (q.alternatives().size() != 4) continue;
                int idx = q.correctIndex();
                if (idx < 0 || idx >= 4) continue;
                validated.add(q);
                if (validated.size() >= 5) break;
            }

            return validated;
        } catch (RestClientException re) {
            re.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }


    private String buildPrompt() {
        return "Gere um quiz com exatamente 5 questões multipla escolha sobre o video game \"Hollow Knight\". "
                + "Retorne APENAS um JSON array (sem explicação, sem introdução) com 5 objects. Cada object deve ter os seguintes fields: "
                + "\"prompt\": uma String com o texto da questão; "
                + "\"alternatives\": um array com exatamente 4 strings de respostas diferentes; "
                + "\"correctIndex\": um integer entre 0 e 3 indicando qual alternativa é a correta. "
                + "Garanta que as questões variem em dificuldade e abranjam diferentes tópicos do jogo (personagens, localizações, items, lore, bosses). "
                + "Exemplo: { \"prompt\": \"Que é o Pale King?\", \"alternatives\": [\"A\",\"B\",\"C\",\"D\"], \"correctIndex\": 2 }.";
    }

    private String escapeJsonString(String s) {
        if (s == null) return null;
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
