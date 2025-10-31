package kz.shift.minesweeper.service;

import kz.shift.minesweeper.exception.IllegalCellRevealException;
import kz.shift.minesweeper.model.Cell;
import kz.shift.minesweeper.model.Game;
import kz.shift.minesweeper.repository.CellRepository;
import org.junit.jupiter.api.BeforeEach;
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
class BoardServiceTests {

    @Mock
    private CellRepository cellRepository;

    @InjectMocks
    private BoardService boardService;

    private Game game;
    private Cell[][] board;

    @BeforeEach
    void setUp() {
        game = new Game(ROWS, COLS, MINES);
        board = game.getBoard();
        game.setId(1L);
    }

    @Test
    void toggleFlag_shouldTurnFlagOn() {
        Cell cell = board[0][0];

        when(cellRepository.findByGameIdAndRowAndCol(1L, 0, 0))
                .thenReturn(Optional.of(cell));
        when(cellRepository.save(any(Cell.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertFalse(cell.isFlagged());
        Cell result = boardService.toggleFlag(game, 0, 0);
        assertTrue(result.isFlagged());

        verify(cellRepository).save(cell);
    }

    @Test
    void toggleFlag_shouldTurnFlagOff() {
        Cell cell = board[1][1];
        cell.setFlagged(true);

        when(cellRepository.findByGameIdAndRowAndCol(1L, 1, 1))
                .thenReturn(Optional.of(cell));
        when(cellRepository.save(any(Cell.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Cell result = boardService.toggleFlag(game, 1, 1);
        assertFalse(result.isFlagged());

        verify(cellRepository).save(cell);
    }

    @Test
    void revealCell_shouldRevealCell_whenNotFlagged() throws IllegalCellRevealException {
        Cell cell = board[2][2];

        when(cellRepository.findByGameIdAndRowAndCol(1L, 2, 2))
                .thenReturn(Optional.of(cell));
        when(cellRepository.save(any(Cell.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertFalse(cell.isRevealed());
        Cell result = boardService.revealCell(game, 2, 2);
        assertTrue(result.isRevealed());

        verify(cellRepository).save(cell);
    }

    @Test
    void revealCell_shouldThrowException_whenCellIsFlagged() {
        Cell cell = board[3][3];
        cell.setFlagged(true);

        when(cellRepository.findByGameIdAndRowAndCol(1L, 3, 3))
                .thenReturn(Optional.of(cell));

        assertThrows(IllegalCellRevealException.class, () -> {
            boardService.revealCell(game, 3, 3);
        });

        verify(cellRepository, never()).save(cell);
    }

    @Test
    void fillBoard_shouldPlaceExactly10Mines() {
        boardService.fillBoard(board, game.getMinesCount());

        int mineCount = 0;
        for (int r = 0; r < board.length; r++) {
            for (int c = 0; c < board[0].length; c++) {
                if (board[r][c].isMine()) {
                    mineCount++;
                }
            }
        }
        assertEquals(game.getMinesCount(), mineCount);
    }
}