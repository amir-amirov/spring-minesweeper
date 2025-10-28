package kz.shift.minesweeper.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import kz.shift.minesweeper.dto.GameDTO;
import kz.shift.minesweeper.service.GameService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static kz.shift.minesweeper.config.GameConstants.MAX_COL_INDEX;
import static kz.shift.minesweeper.config.GameConstants.MAX_ROW_INDEX;

@RestController
@CrossOrigin
@RequestMapping("/api/game")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping()
    public GameDTO startNewGame() {
        return gameService.createNewGame();
    }

    @PostMapping("/{id}/reveal")
    public GameDTO revealCell(@PathVariable("id") @Min(1) Long id,
                              @RequestParam @Min(0) @Max(MAX_ROW_INDEX) int row,
                              @RequestParam @Min(0) @Max(MAX_COL_INDEX) int col) {
        return gameService.revealCell(id, row, col);
    }

    @PostMapping("/{id}/toggle-flag")
    public GameDTO toggleFlag(@PathVariable("id") @Min(1) Long id,
                              @RequestParam @Min(0) @Max(MAX_ROW_INDEX) int row,
                              @RequestParam @Min(0) @Max(MAX_COL_INDEX) int col) {
        return gameService.toggleFlag(id, row, col);
    }
}
