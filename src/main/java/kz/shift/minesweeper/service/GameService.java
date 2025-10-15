package kz.shift.minesweeper.service;

import kz.shift.minesweeper.dto.CellDTO;
import kz.shift.minesweeper.dto.GameDTO;
import kz.shift.minesweeper.model.Cell;
import kz.shift.minesweeper.model.Game;
import kz.shift.minesweeper.repository.GameRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

@Service
public class GameService {

    private final static int ROWS = 10;
    private final static int COLS = 10;
    private final static int MINES = 12;

    @Autowired
    private GameRepository gameRepository;

    public GameDTO createNewGame() {
        Game game = new Game(ROWS, COLS, MINES);
        Cell[][] board = game.getBoard();
        fillRandomMines(board);
        fillAdjacentMinesNumbers(board);
        game = gameRepository.save(game);
        return toDTO(game);
    }

    public GameDTO toggleFlag(Long id, int row, int col) {
        Optional<Game> gameOpt = gameRepository.findById(id);
        Game game = gameOpt.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with ID " + id + " not found"));
        Cell cell = game.getCell(row, col);
        boolean isFlagged = cell.isFlagged();
        if (isFlagged) {
            game.setFlagCount(game.getFlagCount() + 1);
            cell.setFlagged(false);

            if (cell.isMine()) {
                game.setFlaggedMines(game.getFlaggedMines() - 1);
            }
        } else {
            if (game.getFlagCount() > 0) {
                game.setFlagCount(game.getFlagCount() - 1);
                cell.setFlagged(true);

                if (cell.isMine()) {
                    game.setFlaggedMines(game.getFlaggedMines() + 1);
                }
            }
        }
        
        game = gameRepository.save(game);
        return toDTO(game);
    }

    public GameDTO revealCell(Long id, int row, int col) {
        Optional<Game> gameOpt = gameRepository.findById(id);
        Game game = gameOpt.orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game with ID " + id + " not found"));
        Cell[][] board = game.getBoard();
        Cell cell = board[row][col];
        if (cell.isRevealed() || cell.isFlagged()) {
            return toDTO(game);
        }

        board[row][col].setRevealed(true);
        if (board[row][col].isMine()) {
            game.setGameOver(true);
        } else if (board[row][col].getAdjacentMines() == 0) {
            revealCellsAround(board, row, col);
        }
        game = gameRepository.save(game);
        return toDTO(game);
    }

    private boolean isWithinBounds(int row, int col, int height, int width) {
        return row >= 0 && col >= 0 && row < height && col < width;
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
                if (board[i][j].isMine()) {
                    continue;
                }

                int minesCount = countMinesAround(board, i, j);
                board[i][j].setAdjacentMines(minesCount);
            }
        }
    }

    private int countMinesAround(Cell[][] board, int row, int col) {
        int minesCount = 0;
        for (int i = row - 1; i <= row + 1; i++) {
            for (int j = col - 1; j <= col + 1; j++) {
                if (isWithinBounds(i, j, board.length, board[0].length)) {

                    if (i == row && j == col) {
                        continue;
                    }

                    if (board[i][j].isMine()) {
                        minesCount++;
                    }

                }
            }
        }
        return minesCount;
    }

    private void revealCellsAround(Cell[][] board, int row, int col) {
        board[row][col].setRevealed(true);

        List<Cell> queue = new ArrayList<>();
        final List<Point> directions = List.of(
                new Point(1, 0), // down
                new Point(0, 1), // right
                new Point(-1, 0), // up
                new Point(0, -1), // left
                new Point(1, 1), // down-right
                new Point(1, -1), // down-left
                new Point(-1, 1), // up-right
                new Point(-1, -1) // up-left
        );

        queue.add(board[row][col]);

        while (queue.size() > 0) {
            Cell curr = queue.get(0);
            queue.remove(0);

            if (curr.getAdjacentMines() > 0) {
                return;
            }

            for (Point direction : directions) {
                int nextRow = curr.getRow() + direction.y;
                int nextCol = curr.getCol() + direction.x;
                if (isWithinBounds(nextRow, nextCol, ROWS, COLS)) {
                    Cell next = board[nextRow][nextCol];
                    if (next.isMine()) {
                        // do nothing
                    } else if (next.getAdjacentMines() > 0) {
                        next.setRevealed(true);
                    } else if (!next.isRevealed()) {
                        next.setRevealed(true);
                        queue.add(next);
                    }
                }
            }
        }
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

    private class Point {
        int x;
        int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }


}