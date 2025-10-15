package kz.shift.minesweeper.repository;

import kz.shift.minesweeper.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<Game, Long> {
}