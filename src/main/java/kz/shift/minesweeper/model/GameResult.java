package kz.shift.minesweeper.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "results")
@NoArgsConstructor
@Getter
@Setter
public class GameResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "game_id", nullable = false, unique = true)
    @JsonIgnore
    private Game game;

    @Column(nullable = false, length = 50)
    private String playerName;

    @Column(nullable = false)
    private boolean won;

    @Column(nullable = false)
    private int moves;

    @Column(nullable = false)
    private int remainingFlags;

    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;

    public GameResult(String playerName, boolean won, int moves, int remainingFlags) {
        this.playerName = playerName;
        this.won = won;
        this.moves = moves;
        this.remainingFlags = remainingFlags;
    }

    public void setGame(Game game) {
        this.game = game;
        if (game != null && game.getGameResult() != this) {
            game.setGameResult(this);
        }
    }

    @PrePersist
    protected void onCreate() {
        this.timestamp = LocalDateTime.now();
    }
}