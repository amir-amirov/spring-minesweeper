package kz.shift.minesweeper.repository;

import kz.shift.minesweeper.model.Cell;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CellRepository extends JpaRepository<Cell, Long> {
    Optional<Cell> findByGameIdAndRowAndCol(Long gameId, int row, int col);
}
