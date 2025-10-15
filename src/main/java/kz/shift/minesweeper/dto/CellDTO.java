package kz.shift.minesweeper.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CellDTO {
    private boolean mine;
    private boolean revealed;
    private boolean flagged;
    private int adjacentMines;
}