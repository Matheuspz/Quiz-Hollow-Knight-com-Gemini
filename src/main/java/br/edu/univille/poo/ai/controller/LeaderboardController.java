package br.edu.univille.poo.ai.controller;

import br.edu.univille.poo.ai.model.PlayerScore;
import br.edu.univille.poo.ai.service.PlayerScoreService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;


@Controller
@RequestMapping("/leaderboard")
public class LeaderboardController {

    private final PlayerScoreService playerScoreService;

    public LeaderboardController(PlayerScoreService playerScoreService) {
        this.playerScoreService = playerScoreService;
    }

    @GetMapping
    public ModelAndView leaderboard() {
        ModelAndView mv = new ModelAndView("leaderboard");
        List<PlayerScore> leaders = playerScoreService.getTop10Players();
        mv.addObject("leaders", leaders);
        return mv;
    }

    @GetMapping("/top")
    @ResponseBody
    public List<PlayerScore> topPlayers() {
        return playerScoreService.getTop10Players();
    }
}
