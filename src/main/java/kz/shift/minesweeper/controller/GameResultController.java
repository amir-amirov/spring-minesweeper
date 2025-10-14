package kz.shift.minesweeper.controller;

import kz.shift.minesweeper.model.GameResult;
import kz.shift.minesweeper.service.GameResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/results")
public class GameResultController {

    @Autowired
    private GameResultService gameResultService;

    @GetMapping
    public List<GameResult> getResults() {
        return gameResultService.getResults();
    }

    @PostMapping
    public void saveResult(@RequestBody GameResult result) {
    }
}
