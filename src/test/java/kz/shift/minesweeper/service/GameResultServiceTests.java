package kz.shift.minesweeper.service;

import kz.shift.minesweeper.dto.GameResultDTO;
import kz.shift.minesweeper.exception.GameNotFoundException;
import kz.shift.minesweeper.model.Game;
import kz.shift.minesweeper.model.GameResult;
import kz.shift.minesweeper.repository.GameRepository;
import kz.shift.minesweeper.repository.GameResultRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameResultServiceTests {

    @Mock
    private GameResultRepository gameResultRepository;

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private GameResultService gameResultService;

    @Test
    void getResults_shouldReturnAllResultsAsDTOs() {
        // Arrange
        GameResult result1 = new GameResult("Alice", true, 15, 3);
        GameResult result2 = new GameResult("Bob", false, 25, 1);

        when(gameResultRepository.findAll()).thenReturn(Arrays.asList(result1, result2));

        // Act
        List<GameResultDTO> results = gameResultService.getResults();

        // Assert
        assertEquals(2, results.size());

        GameResultDTO dto1 = results.get(0);
        assertEquals("Alice", dto1.getPlayerName());
        assertTrue(dto1.isWon());
        assertEquals(15, dto1.getMoves());
        assertEquals(3, dto1.getRemainingFlags());

        GameResultDTO dto2 = results.get(1);
        assertEquals("Bob", dto2.getPlayerName());
        assertFalse(dto2.isWon());
        assertEquals(25, dto2.getMoves());
        assertEquals(1, dto2.getRemainingFlags());

        verify(gameResultRepository).findAll();
    }

    @Test
    void getResults_shouldReturnEmptyList_whenNoResults() {
        // Arrange
        when(gameResultRepository.findAll()).thenReturn(List.of());

        // Act
        List<GameResultDTO> results = gameResultService.getResults();

        // Assert
        assertTrue(results.isEmpty());
        verify(gameResultRepository).findAll();
    }

    @Test
    void saveResult_shouldSaveResultAndReturnCreated_whenGameExists() {
        // Arrange
        Long gameId = 1L;
        Game game = new Game(10, 10, 10);
        game.setId(gameId);

        GameResult inputResult = new GameResult("Charlie", true, 20, 5);
        inputResult.setTimestamp(null);

        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(gameResultRepository.save(any(GameResult.class)))
                .thenAnswer(invocation -> {
                    GameResult saved = invocation.getArgument(0);
                    saved.setGame(game);
                    // Simulate @PrePersist
                    if (saved.getTimestamp() == null) {
                        saved.setTimestamp(LocalDateTime.now());
                    }
                    return saved;
                });

        // Act
        ResponseEntity<Void> response = gameResultService.saveResult(gameId, inputResult);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNull(response.getBody());

        verify(gameRepository).findById(gameId);
        verify(gameResultRepository).save(inputResult);
        assertSame(game, inputResult.getGame());
        assertNotNull(inputResult.getTimestamp());
    }

    @Test
    void saveResult_shouldThrowGameNotFoundException_whenGameDoesNotExist() {
        // Arrange
        Long gameId = 999L;
        GameResult result = new GameResult("David", false, 30, 0);

        when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                GameNotFoundException.class,
                () -> gameResultService.saveResult(gameId, result)
        );

        verify(gameRepository).findById(gameId);
        verify(gameResultRepository, never()).save(any());
    }
}