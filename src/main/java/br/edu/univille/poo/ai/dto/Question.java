package br.edu.univille.poo.ai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


@JsonIgnoreProperties(ignoreUnknown = true)
public record Question(
    String id,
    String prompt,
    List<String> alternatives,
    int correctIndex
) {

    public Question {
        // Assign an id if none provided
        if (id == null) {
            id = UUID.randomUUID().toString();
        }

        Objects.requireNonNull(prompt, "prompt must not be null");
        Objects.requireNonNull(alternatives, "alternatives must not be null");

        if (alternatives.size() != 4) {
            throw new IllegalArgumentException(
                "alternatives must contain exactly 4 items"
            );
        }

        if (correctIndex < 0 || correctIndex >= alternatives.size()) {
            throw new IllegalArgumentException(
                "correctIndex must be between 0 and 3 (inclusive)"
            );
        }
    }

    public String getCorrectAnswer() {
        return alternatives.get(correctIndex);
    }

    public boolean isCorrect(int selectedIndex) {
        return selectedIndex == correctIndex;
    }

    public static Question of(
        String prompt,
        List<String> alternatives,
        int correctIndex
    ) {
        return new Question(null, prompt, alternatives, correctIndex);
    }
}
