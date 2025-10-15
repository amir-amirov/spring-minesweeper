package kz.shift.minesweeper.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class GameResultDTO {
    private String playerName;
    private boolean won;
    private int moves;
    private int remainingFlags;
    private LocalDateTime timestamp;
}
