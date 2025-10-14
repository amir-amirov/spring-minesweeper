package kz.shift.minesweeper.service;

import jakarta.annotation.PostConstruct;
import kz.shift.minesweeper.model.Cell;
import kz.shift.minesweeper.model.Game;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

@Service
public class GameService {

    private Map<String, Game> games = new HashMap<>();

    @Value("${minesweeper.board.width}")
    private int cols;

    @Value("${minesweeper.board.height}")
    private int rows;

    @Value("${minesweeper.board.mines}")
    private int mines;

    @PostConstruct
    private void validateConfig() {
        if (mines >= rows * cols) {
            throw new IllegalStateException("Invalid config");
        }
    }

    public Game createNewGame() {
        String id = UUID.randomUUID().toString();
        Game newGame = new Game(id, rows, cols, mines);

        Cell[][] board = newGame.getBoard();

        createNewBoard(board, rows, cols);
        games.put(id, newGame);

        return newGame;
    }

    public Game revealCell(String id, int row, int col) {
        Game game = games.get(id);
        Cell[][] board = game.getBoard();
        Cell cell = board[row][col];
        if (cell.isRevealed() || cell.isFlagged()) {
            return game;
        }

        board[row][col].setRevealed(true);
        if (board[row][col].isMine()) {
            game.setGameOver(true);
            return game;
        }

        if (board[row][col].getAdjacentMines() > 0) {
            return game;
        }

        revealCellsAround(id, row, col);

//        if (areAllRevealedOrFlagged(id)) {
//            game.setGameOver(true);
//        }

        return game;
    }

    private Game revealCellsAround(String id, int row, int col) {
        Game game = games.get(id);
        Cell[][] board = game.getBoard();
        board[row][col].setRevealed(true);

        List<Point> queue = new ArrayList<>();
        final List<Point> directions = List.of(
                new Point( 1,0), // down
                new Point(0,1), // right
                new Point(-1,0), // up
                new Point( 0,-1), // left
                new Point( 1,1), // down-right
                new Point( 1,-1), // down-left
                new Point(-1,1), // up-right
                new Point(-1,-1) // up-left
        );

        queue.add(new Point(board[row][col], row, col));

        while (queue.size() > 0) {
            Point curr = queue.get(0);
            queue.remove(0);

//            if (curr.isMine()) {
//                game.setGameOver(true);
//                return game;
//            }

            if (curr.cell.getAdjacentMines() > 0) {
                return game;
            }

            for (Point direction : directions) {
                int nextRow = curr.row + direction.row;
                int nextCol = curr.col + direction.col;
                if (isWithinBounds(nextRow, nextCol, rows, cols)) {
                    Cell next = board[nextRow][nextCol];
                    if (next.isMine()) {
                        // do nothing
                    } else if (next.getAdjacentMines() > 0) {
                        next.setRevealed(true);
                    } else if (!next.isRevealed()) {
                        next.setRevealed(true);
                        queue.add(new Point(next, nextRow, nextCol));
                    }
                }

            }

        }

        return game;

    }

    private boolean areAllRevealedOrFlagged(String id) {
        Game game = games.get(id);
        Cell[][] board = game.getBoard();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (board[i][j].isRevealed() != true && board[i][j].isFlagged() != true) {
                    return false;
                }
            }
        }

        return true;
    }

    public Game toggleFlag(String id, int row, int col) {
        Game game = games.get(id);
        Cell[][] board = game.getBoard();
        Cell cell = board[row][col];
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

//        if (areAllRevealedOrFlagged(id)) {
//            System.out.println("All");
//            game.setGameOver(true);
//        }
        return game;
    }

    private void createNewBoard(Cell[][] board, int rows, int cols) {

        // Создаем пустую карту
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                board[i][j] = new Cell();
            }
        }

        fillRandomMinesPoints(board, rows,cols);
        fillCellNumbers(board, rows, cols);

    }

    private void fillRandomMinesPoints(Cell[][] board, int rows, int cols) {

        Set<String> points = new HashSet<>();

        Random rand = new Random();
        while (points.size() < mines) {
            int row = rand.nextInt(rows);
            int col = rand.nextInt(cols);

            String point = String.format("%d,%d", row, col);
            points.add(point);
        }

        for (String point : points) {
            String[] pointArr = point.split(",");

            int row = Integer.parseInt(pointArr[0]);
            int col = Integer.parseInt(pointArr[1]);

            board[row][col].setMine(true);
        }
    }

    private void fillCellNumbers(Cell[][] board, int rows, int cols) {

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (board[i][j].isMine()) {
                    continue;
                }

                int minesCount = countMinesAround(board, i, j);
                board[i][j].setAdjacentMines(minesCount);
            }
        }

    }

    private boolean isWithinBounds(int row, int col, int height, int width) {
        return row >= 0 && col >= 0 && row < height && col < width;
    }

    private int countMinesAround(Cell[][] board, int row, int col) {
        int minesCount = 0;
        for (int i = row - 1; i <= row + 1; i ++) {
            for (int j = col - 1; j <= col + 1; j ++) {
                if (isWithinBounds(i, j, board.length, board[0].length)) {

                    if (board[i][j].isMine()) {
                       minesCount++;
                    }

                }
            }
        }

        return minesCount;
//        row-1, col-1
//        row-1, col
//        row-1, col+1
//        row, col-1
//        row, col
//        row, col+1
//        row+1, col-1
//        row+1, col
//        row+1, col+1
    }

    class Point {
        int row;
        int col;
        Cell cell;

        Point(Cell cell, int row, int col) {
            this.cell = cell;
            this.row = row;
            this.col = col;
        }

        Point(int row, int col) {
            this.row = row;
            this.col = col;
        }
    }
}
