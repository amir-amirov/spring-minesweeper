package kz.shift.minesweeper.exception;

public class GameNotFoundException extends RuntimeException {
    public GameNotFoundException() {
    }

    public GameNotFoundException(Long id) {
        super(String.format("Game with ID %d not found", id));
    }

    public GameNotFoundException(String message) {
        super(message);
    }

    public GameNotFoundException(Throwable cause) {
        super(cause);
    }

    public GameNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
