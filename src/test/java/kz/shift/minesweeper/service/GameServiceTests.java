package kz.shift.minesweeper.service;

import kz.shift.minesweeper.dto.GameDTO;
import kz.shift.minesweeper.exception.GameNotFoundException;
import kz.shift.minesweeper.exception.IllegalCellRevealException;
import kz.shift.minesweeper.model.Cell;
import kz.shift.minesweeper.model.Game;
import kz.shift.minesweeper.repository.GameRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static kz.shift.minesweeper.controller.GameController.COLS;
import static kz.shift.minesweeper.controller.GameController.MINES;
import static kz.shift.minesweeper.controller.GameController.ROWS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameServiceTests {

    @Mock
    private BoardService boardService;

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private GameService gameService;

    @Test
    void createNewGame_shouldCreateAndSaveGameWithFilledBoard() {
        // Arrange
        Game game = new Game(ROWS, COLS, MINES);
        game.setId(1L);

        when(gameRepository.save(any(Game.class))).thenReturn(game);

        // Act
        GameDTO result = gameService.createNewGame(ROWS, COLS, MINES);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(ROWS, result.getRows());
        assertEquals(COLS, result.getCols());
        assertEquals(MINES, result.getMinesCount());
        assertEquals(MINES, result.getFlagCount());
        assertFalse(result.isGameOver());

        verify(gameRepository).save(any(Game.class));
    }

    @Test
    void toggleFlag_shouldDoNothing_whenNoFlagsLeft_andAdding() {
        Game game = new Game(ROWS, COLS, MINES);
        game.setId(1L);
        game.setFlagCount(0); // no flags left
        game.setFlaggedMines(0);

        Cell cell = game.getBoard()[2][2];
        cell.setFlagged(false);
        cell.setMine(false);

        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        when(boardService.getCellOrElseThrow(1L, 2, 2)).thenReturn(cell);

        GameDTO result = gameService.toggleFlag(1L, 2, 2);

        assertEquals(0, result.getFlagCount());
        verify(boardService, never()).toggleFlag(any(), anyInt(), anyInt());
        verify(gameRepository, never()).save(any());
    }

    @Test
    void toggleFlag_shouldRemoveFlag_whenCellIsFlagged_andIsMine() {
        Game game = new Game(ROWS, COLS, MINES);
        game.setId(1L);
        game.setFlagCount(1);
        game.setFlaggedMines(1);

        Cell cell = game.getBoard()[1][1];
        cell.setFlagged(true);
        cell.setMine(true);

        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        when(boardService.getCellOrElseThrow(1L, 1, 1)).thenReturn(cell);
        when(boardService.toggleFlag(game, 1, 1)).thenReturn(cell);
        when(gameRepository.save(game)).thenReturn(game);

        GameDTO result = gameService.toggleFlag(1L, 1, 1);

        assertEquals(2, result.getFlagCount()); // +1 because removing flag
        assertEquals(0, result.getFlaggedMines()); // -1 because mine
        verify(gameRepository).save(game);
    }

    @Test
    void toggleFlag_shouldDecreaseFlaggedMines_whenUnflaggingMine() {
        // Arrange
        Game game = new Game(ROWS, COLS, MINES);
        game.setId(1L);
        game.setFlagCount(11);
        game.setFlaggedMines(1);

        Cell cell = game.getBoard()[1][1];
        cell.setFlagged(true);
        cell.setMine(true);

        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        when(boardService.getCellOrElseThrow(1L, 1, 1)).thenReturn(cell);
        when(boardService.toggleFlag(game, 1, 1)).thenReturn(cell);
        when(gameRepository.save(game)).thenReturn(game);

        // Act
        GameDTO result = gameService.toggleFlag(1L, 1, 1);

        // Assert
        assertEquals(12, result.getFlagCount());
        assertEquals(0, result.getFlaggedMines());
    }

    @Test
    void toggleFlag_shouldThrowException_whenGameNotFound() {
        // Arrange
        when(gameRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(GameNotFoundException.class, () -> {
            gameService.toggleFlag(99L, 0, 0);
        });

        verify(gameRepository, never()).save(any());
    }

    @Test
    void revealCell_shouldSetGameOver_whenMine() throws IllegalCellRevealException {
        // Arrange
        Game game = new Game(ROWS, COLS, MINES);
        game.setId(1L);
        game.setGameOver(false);

        Cell mineCell = game.getBoard()[2][2];
        mineCell.setMine(true);
        mineCell.setRevealed(false);

        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        when(boardService.revealCell(game, 2, 2)).thenReturn(mineCell);
        when(gameRepository.save(game)).thenReturn(game);

        // Act
        GameDTO result = gameService.revealCell(1L, 2, 2);

        // Assert
        assertTrue(result.isGameOver());
        verify(gameRepository).save(game);
    }

    @Test
    void revealCell_shouldThrowException_whenGameNotFound() throws IllegalCellRevealException {
        // Arrange
        when(gameRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(GameNotFoundException.class, () -> {
            gameService.revealCell(99L, 0, 0);
        });

        verify(boardService, never()).revealCell(any(), anyInt(), anyInt());
    }
}
