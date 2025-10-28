package kz.shift.minesweeper.service;

import kz.shift.minesweeper.dto.GameResultDTO;
import kz.shift.minesweeper.exception.GameNotFoundException;
import kz.shift.minesweeper.model.Game;
import kz.shift.minesweeper.model.GameResult;
import kz.shift.minesweeper.repository.GameRepository;
import kz.shift.minesweeper.repository.GameResultRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GameResultService {

    private final GameResultRepository gameResultRepository;
    private final GameRepository gameRepository;

    public GameResultService(GameResultRepository gameResultRepository, GameRepository gameRepository) {
        this.gameResultRepository = gameResultRepository;
        this.gameRepository = gameRepository;
    }

    public List<GameResultDTO> getResults() {
        List<GameResult> gameResults = gameResultRepository.findAll();
        List<GameResultDTO> gameResultDTOS = new ArrayList<>();
        for (GameResult gameResult : gameResults) {
            gameResultDTOS.add(toDTO(gameResult));
        }
        return gameResultDTOS;
    }

    public ResponseEntity<Void> saveResult(Long gameID, GameResult gameResult) {
        Game game = gameRepository.findById(gameID)
                .orElseThrow(() -> new GameNotFoundException(gameID));
        gameResult.setGame(game);
        gameResultRepository.save(gameResult);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    private GameResultDTO toDTO(GameResult gameResult) {
        return new GameResultDTO(
                gameResult.getPlayerName(),
                gameResult.isWon(),
                gameResult.getMoves(),
                gameResult.getRemainingFlags(),
                gameResult.getTimestamp()
        );
    }

}
