package kz.shift.minesweeper.repository;

import kz.shift.minesweeper.model.GameResult;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameResultRepository extends JpaRepository<GameResult, Long> {
}