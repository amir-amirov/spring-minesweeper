package kz.shift.minesweeper.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GameDTO {
    private Long id;
    private int rows;
    private int cols;
    private int minesCount;
    private int flagCount;
    private int flaggedMines;
    private boolean gameOver;
    private CellDTO[][] board;
}