package kz.shift.minesweeper.service;

import kz.shift.minesweeper.dto.CellDTO;
import kz.shift.minesweeper.dto.GameDTO;
import kz.shift.minesweeper.exception.GameNotFoundException;
import kz.shift.minesweeper.exception.IllegalCellRevealException;
import kz.shift.minesweeper.model.Cell;
import kz.shift.minesweeper.model.Game;
import kz.shift.minesweeper.repository.GameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import static kz.shift.minesweeper.config.GameConstants.MINES;
import static kz.shift.minesweeper.config.GameConstants.ROWS;
import static kz.shift.minesweeper.config.GameConstants.COLS;

@Service
public class GameService {
    private static final Logger logger = LoggerFactory.getLogger(GameService.class);

    private final BoardService boardService;
    private final GameRepository gameRepository;

    public GameService(BoardService boardService, GameRepository gameRepository) {
        this.boardService = boardService;
        this.gameRepository = gameRepository;
    }

    public GameDTO createNewGame() {
        Game game = new Game(ROWS, COLS, MINES);
        boardService.initializeBoard(game.getBoard());
        return toDTO(gameRepository.save(game));
    }

    public GameDTO toggleFlag(Long gameID, int row, int col) {
        Game game = getGameOrThrow(gameID);
        Cell cell = boardService.toggleFlag(game, row, col);
        boolean isFlagged = cell.isFlagged();
        if (isFlagged) {
            game.setFlagCount(game.getFlagCount() + 1);
            if (cell.isMine()) {
                game.setFlaggedMines(game.getFlaggedMines() - 1);
            }
        } else {
            if (game.getFlagCount() > 0) {
                game.setFlagCount(game.getFlagCount() - 1);
                if (cell.isMine()) {
                    game.setFlaggedMines(game.getFlaggedMines() + 1);
                }
            }
        }
        return toDTO(gameRepository.save(game));
    }

    public GameDTO revealCell(Long gameID, int row, int col) {
        Game game = getGameOrThrow(gameID);
        try {
            Cell revealed = boardService.revealCell(game, row, col);
            if (revealed.isMine()) {
                game.setGameOver(true);
            }
        } catch (IllegalCellRevealException e) {
            // cell is flagged and cannot be revealed
            logger.info("Flagged cell cannot be revealed. Tried to reveal cell with row {}, column {} and gameID {}", row, col, game.getId());
        }
        game = gameRepository.save(game);
        return toDTO(game);
    }

    private Game getGameOrThrow(Long gameID) {
        return gameRepository.findById(gameID)
                .orElseThrow(() -> {
                    logger.error("Game not found with ID: {}", gameID);
                    return new GameNotFoundException(gameID);
                });
    }

    private GameDTO toDTO(Game game) {
        Cell[][] board = game.getBoard();
        CellDTO[][] dtoBoard = new CellDTO[game.getRows()][game.getCols()];

        for (int i = 0; i < game.getRows(); i++) {
            for (int j = 0; j < game.getCols(); j++) {
                Cell cell = board[i][j];
                dtoBoard[i][j] = new CellDTO(
                        cell.isMine(),
                        cell.isRevealed(),
                        cell.isFlagged(),
                        cell.getAdjacentMines()
                );
            }
        }

        return new GameDTO(
                game.getId(),
                game.getRows(),
                game.getCols(),
                game.getMinesCount(),
                game.getFlagCount(),
                game.getFlaggedMines(),
                game.isGameOver(),
                dtoBoard
        );
    }
}