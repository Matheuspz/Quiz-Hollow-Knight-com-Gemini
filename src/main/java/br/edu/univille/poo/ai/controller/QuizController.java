package br.edu.univille.poo.ai.controller;

import br.edu.univille.poo.ai.dto.Question;
import br.edu.univille.poo.ai.service.PlayerScoreService;
import br.edu.univille.poo.ai.service.QuizService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/quiz")
public class QuizController {

    private final QuizService quizService;
    private final PlayerScoreService playerScoreService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public QuizController(
        QuizService quizService,
        PlayerScoreService playerScoreService
    ) {
        this.quizService = quizService;
        this.playerScoreService = playerScoreService;
    }

    @GetMapping
    public ModelAndView showQuiz() {
        ModelAndView mv = new ModelAndView("quiz");
        List<Question> questions = quizService.generateQuiz();
        if (questions == null) {
            questions = new ArrayList<>();
        }

        mv.addObject("questions", questions);
        mv.addObject("perguntas", questions);

        try {
            String questionsJson = objectMapper.writeValueAsString(questions);
            mv.addObject("questionsJson", questionsJson);
            mv.addObject("questoesJson", questionsJson);
        } catch (Exception e) {
            mv.addObject("questionsJson", "[]");
            mv.addObject("questoesJson", "[]");
        }

        return mv;
    }

    @PostMapping("/submit")
    public ModelAndView submitQuiz(@RequestParam Map<String, String> params) {
        ModelAndView mv = new ModelAndView("quizResult");

        String questionsJson = params.get("questoesJson");
        if (questionsJson == null) {
            questionsJson = params.get("questionsJson");
        }

        List<Question> questions = new ArrayList<>();
        if (questionsJson != null && !questionsJson.isBlank()) {
            try {
                questions = objectMapper.readValue(
                    questionsJson,
                    new TypeReference<List<Question>>() {}
                );
            } catch (Exception e) {
                e.printStackTrace();
                questions = new ArrayList<>();
            }
        }

        int correctCount = 0;
        List<Result> results = new ArrayList<>();

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String respostaKeyPt = "resposta-" + i;
            String respostaKeyEn = "answer-" + i;
            Integer selected = null;
            boolean correct = false;

            if (
                params.containsKey(respostaKeyPt) ||
                params.containsKey(respostaKeyEn)
            ) {
                String raw = params.containsKey(respostaKeyPt)
                    ? params.get(respostaKeyPt)
                    : params.get(respostaKeyEn);
                try {
                    selected = Integer.parseInt(raw);
                } catch (NumberFormatException ignored) {
                    selected = null;
                }
            }

            if (
                selected != null &&
                selected >= 0 &&
                selected < q.alternatives().size()
            ) {
                correct = selected == q.correctIndex();
                if (correct) correctCount++;
            } else {
                correct = false;
            }

            results.add(
                new Result(
                    q.prompt(),
                    q.alternatives(),
                    q.correctIndex(),
                    selected,
                    correct
                )
            );
        }

        String playerName = params.get("nomeJogador");
        if (playerName == null) {
            playerName = params.get("playerName");
        }
        if (playerName != null && !playerName.isBlank()) {
            try {
                playerScoreService.savePlayerScore(playerName, correctCount);
                mv.addObject("playerName", playerName);
                mv.addObject("nomeJogador", playerName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        mv.addObject("score", correctCount);
        mv.addObject("pontuacao", correctCount);

        mv.addObject("total", questions.size());
        mv.addObject("totalPerguntas", questions.size());

        mv.addObject("results", results);
        mv.addObject("resultados", results);

        return mv;
    }

    private static record Result(
        String prompt,
        List<String> alternatives,
        int correctIndex,
        Integer selectedIndex,
        boolean correct
    ) {
        public String getPrompt() {
            return prompt;
        }

        public List<String> getAlternatives() {
            return alternatives;
        }

        public int getCorrectIndex() {
            return correctIndex;
        }

        public Integer getSelectedIndex() {
            return selectedIndex;
        }

        public boolean isCorrect() {
            return correct;
        }

        public String getSelectedAnswerText() {
            if (
                selectedIndex == null ||
                selectedIndex < 0 ||
                selectedIndex >= alternatives.size()
            ) return null;
            return alternatives.get(selectedIndex);
        }

        public String getCorrectAnswerText() {
            if (
                correctIndex < 0 || correctIndex >= alternatives.size()
            ) return null;
            return alternatives.get(correctIndex);
        }
    }
}
