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

@RestController
@CrossOrigin
@RequestMapping("/api/game")
public class GameController {

    public static final int ROWS = 10;
    public static final int COLS = 10;
    public static final int MINES = 12;
    public static final int MAX_ROW_INDEX = ROWS - 1;
    public static final int MAX_COL_INDEX = COLS - 1;

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping()
    public GameDTO startNewGame() {
        return gameService.createNewGame(ROWS, COLS, MINES);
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
