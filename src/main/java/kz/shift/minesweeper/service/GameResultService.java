package kz.shift.minesweeper.service;

import kz.shift.minesweeper.dto.GameResultDTO;
import kz.shift.minesweeper.exception.GameNotFoundException;
import kz.shift.minesweeper.model.Game;
import kz.shift.minesweeper.model.GameResult;
import kz.shift.minesweeper.repository.GameRepository;
import kz.shift.minesweeper.repository.GameResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class GameResultService {
    private static final Logger logger = LoggerFactory.getLogger(GameResultService.class);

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
        Optional<Game> gameOpt = gameRepository.findById(gameID);
        Game game = gameOpt.orElseThrow(() -> {
            logger.error("Game not found with ID: {}", gameID);
            return new GameNotFoundException(gameID);
        });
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
