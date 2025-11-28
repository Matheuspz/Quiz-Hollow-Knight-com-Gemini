package br.edu.univille.poo.ai.service;

import br.edu.univille.poo.ai.model.PlayerScore;
import br.edu.univille.poo.ai.repository.PlayerScoreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Service responsible for persisting and querying player scores.
 *
 * Responsibilities:
 * - Validate and normalize incoming player names and scores.
 * - Persist new player score records.
 * - Expose a method to retrieve the top 10 players by score.
 */
@Service
public class PlayerScoreService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PlayerScoreService.class);

    private final PlayerScoreRepository repository;

    public PlayerScoreService(PlayerScoreRepository repository) {
        this.repository = repository;
    }

    /**
     * Save a player's score into the database.
     * This method will normalize the player name and clamp the score to be non-negative.
     *
     * @param playerName raw player name (may be null or blank)
     * @param score      player's score (may be negative)
     * @return the saved {@link PlayerScore} entity
     */
    @Transactional
    public PlayerScore savePlayerScore(String playerName, int score) {
        String normalized = normalizeName(playerName);
        int safeScore = Math.max(0, score);

        PlayerScore ps = new PlayerScore();
        ps.setPlayerName(normalized);
        ps.setScore(safeScore);

        PlayerScore saved = repository.save(ps);
        LOGGER.info("Saved player score: {} -> {}", saved.getPlayerName(), saved.getScore());
        return saved;
    }

    /**
     * Returns the top 10 player scores ordered by score descending.
     *
     * @return list of up to 10 top {@link PlayerScore} entries
     */
    @Transactional(readOnly = true)
    public List<PlayerScore> getTop10Players() {
        return repository.findTop10ByOrderByScoreDesc();
    }

    /**
     * Normalize the player's name before saving:
     * - Trim whitespace
     * - Replace empty names with 'Anonymous'
     * - Limit length to a reasonable maximum (e.g. 64 chars)
     *
     * @param raw the raw name provided by the client
     * @return normalized name
     */
    private String normalizeName(String raw) {
        if (Objects.isNull(raw)) {
            return "Anonymous";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "Anonymous";
        }
        // Optionally remove problematic characters (basic sanitization)
        // Keep it simple: collapse multiple whitespace and limit length.
        trimmed = trimmed.replaceAll("\\s+", " ");
        final int MAX = 64;
        if (trimmed.length() > MAX) {
            trimmed = trimmed.substring(0, MAX);
        }
        return trimmed;
    }
}
