package kz.shift.minesweeper.controller;

import jakarta.validation.constraints.Min;
import kz.shift.minesweeper.dto.GameResultDTO;
import kz.shift.minesweeper.model.GameResult;
import kz.shift.minesweeper.service.GameResultService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/results")
public class GameResultController {

    private final GameResultService gameResultService;

    public GameResultController(GameResultService gameResultService) {
        this.gameResultService = gameResultService;
    }

    @GetMapping
    public List<GameResultDTO> getResults() {
        return gameResultService.getResults();
    }

    @PostMapping("/{gameID}")
    public ResponseEntity<Void> saveResult(@PathVariable @Min(1) Long gameID,
                                           @RequestBody GameResult result) {
        return gameResultService.saveResult(gameID, result);
    }
}
