package kz.shift.minesweeper.exception;

public class GameNotFoundException extends RuntimeException {
    public GameNotFoundException(Long id) {
        super(String.format("Game with ID %d not found", id));
    }
}
