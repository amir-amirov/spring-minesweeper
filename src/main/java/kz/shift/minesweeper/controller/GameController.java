package kz.shift.minesweeper.controller;

import kz.shift.minesweeper.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import kz.shift.minesweeper.model.Game;

@RestController
@RequestMapping("/api")
public class GameController {
    @Autowired
    private GameService gameService;

    @PostMapping("/game")
    public Game startNewGame() {
        return gameService.createNewGame();
    }

    @PostMapping("/game/{id}/reveal")
    public Game revealCell(@PathVariable("id") String id, @RequestParam int row, @RequestParam int col) {
        return gameService.revealCell(id, row, col);
    }

    @PostMapping("/game/{id}/toggle-flag")
    public Game toggleFlag(@PathVariable("id") String id, @RequestParam int row, @RequestParam int col) {
        return gameService.toggleFlag(id, row, col);
    }
}
