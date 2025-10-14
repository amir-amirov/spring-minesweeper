package kz.shift.minesweeper.service;

import kz.shift.minesweeper.model.GameResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class GameResultService {
    public List<GameResult> getResults() {
        return getMockResults();
    }

    private List<GameResult> getMockResults() {
        List<GameResult> results = new ArrayList<>();

        // Result 1: A Win!
        GameResult win1 = new GameResult();
        win1.setPlayerName("Neo");
        win1.setWon(true);
        win1.setMoves(125);
        win1.setRemainingFlags(0);
        win1.setTimestamp(LocalDateTime.of(2025, 10, 14, 10, 30, 15));
        results.add(win1);

        // Result 2: A Loss
        GameResult loss1 = new GameResult();
        loss1.setPlayerName("Trinity");
        loss1.setWon(false);
        loss1.setMoves(45);
        loss1.setRemainingFlags(5);
        loss1.setTimestamp(LocalDateTime.of(2025, 10, 14, 11, 0, 0));
        results.add(loss1);

        // Result 3: Another Win, great moves
        GameResult win2 = new GameResult();
        win2.setPlayerName("Morpheus");
        win2.setWon(true);
        win2.setMoves(98);
        win2.setRemainingFlags(2);
        win2.setTimestamp(LocalDateTime.of(2025, 10, 13, 15, 22, 40));
        results.add(win2);

        // Result 4: Another Loss, few moves
        GameResult loss2 = new GameResult();
        loss2.setPlayerName("Cypher");
        loss2.setWon(false);
        loss2.setMoves(12);
        loss2.setRemainingFlags(10);
        loss2.setTimestamp(LocalDateTime.of(2025, 10, 13, 9, 5, 50));
        results.add(loss2);

        return results;
    }
}
