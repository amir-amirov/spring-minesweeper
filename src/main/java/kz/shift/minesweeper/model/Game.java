package kz.shift.minesweeper.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "games")
@NoArgsConstructor
@Getter
@Setter
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "game")
    private List<Cell> cells = new ArrayList<>();

    @OneToOne(mappedBy = "game")
    private GameResult gameResult;

    @Column(name = "rows", nullable = false)
    private int rows;

    @Column(name = "cols", nullable = false)
    private int cols;

    @Column(name = "mines_count", nullable = false)
    private int minesCount;

    @Column(name = "flag_count", nullable = false)
    private int flagCount;

    @Column(name = "flagged_mines", nullable = false)
    private int flaggedMines;

    @Column(name = "game_over", nullable = false)
    private boolean gameOver;

    public Game(int rows, int cols, int minesCount) {
        this.rows = rows;
        this.cols = cols;
        this.minesCount = minesCount;
        this.flagCount = minesCount;
        this.flaggedMines = 0;
        this.gameOver = false;

        initializeBoard();
    }

    private void initializeBoard() {
        cells.clear();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Cell cell = new Cell(row, col, false, false, false, 0);
                cell.setGame(this);
                cells.add(cell);
            }
        }
    }

    public Cell getCell(int row, int col) {
        for (Cell cell : cells) {
            if (cell.getRow() == row && cell.getCol() == col) {
                return cell;
            }
        }

        throw new IllegalArgumentException("Cell is not found.");
    }

    public void addCell(Cell cell) {
        cells.add(cell);
        cell.setGame(this);
    }

    public void setGameResult(GameResult gameResult) {
        this.gameResult = gameResult;
        if (gameResult != null && gameResult.getGame() != this) {
            gameResult.setGame(this);
        }
    }

    public Cell[][] getBoard() {
        Cell[][] board = new Cell[rows][cols];
        for (Cell cell : cells) {
            if (cell.getRow() < rows && cell.getCol() < cols) {
                board[cell.getRow()][cell.getCol()] = cell;
            }
        }
        return board;
    }
}