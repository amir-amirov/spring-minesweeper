package kz.shift.minesweeper.controller;

import kz.shift.minesweeper.dto.GameDTO;
import kz.shift.minesweeper.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class GameController {

    @Autowired
    private GameService gameService;

    @PostMapping("/game")
    public GameDTO startNewGame() {
        return gameService.createNewGame();
    }

    @PostMapping("/game/{id}/reveal")
    public GameDTO revealCell(@PathVariable("id") Long id, @RequestParam int row, @RequestParam int col) {
        return gameService.revealCell(id, row, col);
    }

    @PostMapping("/game/{id}/toggle-flag")
    public GameDTO toggleFlag(@PathVariable("id") Long id, @RequestParam int row, @RequestParam int col) {
        return gameService.toggleFlag(id, row, col);
    }
}
