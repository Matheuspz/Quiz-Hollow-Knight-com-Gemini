package br.edu.univille.poo.ai.repository;

import br.edu.univille.poo.ai.model.PlayerScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for persisting player scores.
 *
 * Provides a convenience method to retrieve the top 10 players ordered by score descending.
 */
@Repository
public interface PlayerScoreRepository extends JpaRepository<PlayerScore, Long> {

    /**
     * Return the top 10 player scores ordered by highest score first.
     *
     * Spring Data JPA will implement this method automatically based on the method name.
     *
     * @return list of up to 10 PlayerScore entries ordered by score descending
     */
    List<PlayerScore> findTop10ByOrderByScoreDesc();
}
