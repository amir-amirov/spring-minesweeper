package kz.shift.minesweeper.exception;

// This exception is not for frontend client
public class IllegalCellRevealException extends Exception {
    public IllegalCellRevealException() {
    }

    public IllegalCellRevealException(Long gameID, int row, int col) {
        super(String.format("Flagged cell cannot be revealed. Tried to reveal flagged cell with row %d, column %d and game ID %d", row, col, gameID));
    }

    public IllegalCellRevealException(String message) {
        super(message);
    }

    public IllegalCellRevealException(Throwable cause) {
        super(cause);
    }

    public IllegalCellRevealException(String message, Throwable cause) {
        super(message, cause);
    }
}
