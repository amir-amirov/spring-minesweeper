package kz.shift.minesweeper.service;

import kz.shift.minesweeper.exception.CellNotFoundException;
import kz.shift.minesweeper.exception.IllegalCellRevealException;
import kz.shift.minesweeper.model.Cell;
import kz.shift.minesweeper.model.Game;
import kz.shift.minesweeper.repository.CellRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static kz.shift.minesweeper.config.GameConstants.COLS;
import static kz.shift.minesweeper.config.GameConstants.MINES;
import static kz.shift.minesweeper.config.GameConstants.ROWS;

@Service
public class BoardService {
    private static final Logger logger = LoggerFactory.getLogger(BoardService.class);

    private final Point[] directions = {
            new Point(1, 0), // down
            new Point(0, 1), // right
            new Point(-1, 0), // up
            new Point(0, -1), // left
            new Point(1, 1), // down-right
            new Point(1, -1), // down-left
            new Point(-1, 1), // up-right
            new Point(-1, -1) // up-left
    };
    private final CellRepository cellRepository;

    public BoardService(CellRepository cellRepository) {
        this.cellRepository = cellRepository;
    }

    public void fillBoard(Cell[][] board) {
        fillRandomMines(board);
        fillAdjacentMinesNumbers(board);
    }

    /**
     * <p>
     * Toggles flag for a cell at the specified row and column in the game's board.
     *
     * @param game the current game instance
     * @param row  the row index of the cell (0-based)
     * @param col  the column index of the cell (0-based)
     * @return the cell with toggled flag if successful
     */
    public Cell toggleFlag(Game game, int row, int col) {
        Cell cell = getCellOrElseThrow(game.getId(), row, col);
        cell.setFlagged(!cell.isFlagged());
        return cellRepository.save(cell);
    }

    /**
     * <p>
     * Reveals the cell at the specified row and column in the game's board.
     * This method enforces board-specific rules: it throws a checked exception if the cell is flagged,
     * forcing the caller (e.g., GameService) to explicitly handle this case without duplicating validation logic.
     * The use of a checked exception (extending Exception) for IllegalCellRevealException is intentional to ensure
     * not sent to frontend client. This exception is not meant to be sent to frontend client! Making it unchecked exception
     * would accidentally create case where this exception is propagated to globalExceptionHandler and sent to frontend client,
     * which is not good.
     * </p>
     * <p>
     * Note: These exceptions are internal and should not be exposed to frontend clients. The calling service
     * (e.g., GameService) must catch them.
     * </p>
     *
     * @param game the current game instance
     * @param row  the row index of the cell (0-based)
     * @param col  the column index of the cell (0-based)
     * @return the revealed Cell if successful
     * @throws IllegalCellRevealException if the cell is flagged (checked to force handling)
     */
    public Cell revealCell(Game game, int row, int col) throws IllegalCellRevealException {
        Cell[][] board = game.getBoard();
        Cell cell = getCellOrElseThrow(game.getId(), row, col);
        if (cell.isRevealed()) {
            logger.info("Cell already revealed for game ID {}, row {}, col {}", game.getId(), row, col);
            return cell;
        } else if (cell.isFlagged()) {
            logger.info("Attempt to reveal flagged cell for game ID {}, row {}, col {}", game.getId(), row, col);
            throw new IllegalCellRevealException(game.getId(), row, col);
        }
        cell.setRevealed(true);
        if (!cell.isMine() && cell.getAdjacentMines() == 0) {
            revealCellsAround(board, row, col);
        }
        return cellRepository.save(cell);
    }

    public Cell getCellOrElseThrow(Long gameID, int row, int col) {
        Optional<Cell> cellOpt = cellRepository.findByGameIdAndRowAndCol(gameID, row, col);
        return cellOpt.orElseThrow(() -> {
            logger.error("Cell not found for game ID {}, row {}, col {}", gameID, row, col);
            return new CellNotFoundException(gameID, row, col);
        });
    }

    private Optional<Cell> getCell(Cell[][] board, int row, int col) {
        if (row >= 0 && row < board.length && col >= 0 && col < board[0].length) {
            return Optional.of(board[row][col]);
        }
        return Optional.empty();
    }

    private void fillRandomMines(Cell[][] board) {
        Set<Cell> mines = new HashSet<>();
        Random rand = new Random();
        while (mines.size() < MINES) {
            int row = rand.nextInt(ROWS);
            int col = rand.nextInt(COLS);

            Cell cell = board[row][col];
            cell.setMine(true);

            mines.add(cell);
        }
    }

    private void fillAdjacentMinesNumbers(Cell[][] board) {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                int minesCount = countMinesAround(board, i, j);
                board[i][j].setAdjacentMines(minesCount);
            }
        }
    }

    private int countMinesAround(Cell[][] board, int row, int col) {
        int minesCount = 0;
        for (int i = row - 1; i <= row + 1; i++) {
            for (int j = col - 1; j <= col + 1; j++) {
                if (i == row && j == col) {
                    continue;
                }
                Optional<Cell> cellOpt = getCell(board, i, j);
                if (cellOpt.isPresent() && cellOpt.get().isMine()) {
                    minesCount++;
                }
            }
        }
        return minesCount;
    }

    private void revealCellsAround(Cell[][] board, int row, int col) {
        board[row][col].setRevealed(true);

        List<Cell> queue = new ArrayList<>();

        queue.add(board[row][col]);

        while (queue.size() > 0) {
            Cell curr = queue.remove(0);
            if (curr.getAdjacentMines() > 0) {
                continue;
            }

            for (Point direction : directions) {
                int nextRow = curr.getRow() + direction.y;
                int nextCol = curr.getCol() + direction.x;
                Optional<Cell> nextOpt = getCell(board, nextRow, nextCol);
                if (nextOpt.isPresent()) {
                    Cell next = nextOpt.get();
                    if (!next.isMine() && !next.isFlagged() && !next.isRevealed()) {
                        queue.add(next);
                        next.setRevealed(true);
                    }
                }
            }
        }
    }

    private class Point {
        int x;
        int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}
