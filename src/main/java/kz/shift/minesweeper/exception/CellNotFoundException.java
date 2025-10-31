package kz.shift.minesweeper.exception;

public class CellNotFoundException extends RuntimeException {
    public CellNotFoundException(Long gameID, int row, int col) {
        super(String.format("Cell with row %d, column %d and game ID %d not found", row, col, gameID));
    }
}
