package kz.shift.minesweeper.exception;

public class CellNotFoundException extends RuntimeException {
    public CellNotFoundException() {
    }

    public CellNotFoundException(Long gameID, int row, int col) {
        super(String.format("Cell with row %d, column %d and game ID %d not found", row, col, gameID));
    }

    public CellNotFoundException(String message) {
        super(message);
    }

    public CellNotFoundException(Throwable cause) {
        super(cause);
    }

    public CellNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
