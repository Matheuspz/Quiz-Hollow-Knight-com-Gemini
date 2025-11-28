package br.edu.univille.poo.ai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GeminiAPI {

    @Value("${gemini.api.key}")
    private String apiKey;

    public String getKey() {
        return apiKey;
    }
}
