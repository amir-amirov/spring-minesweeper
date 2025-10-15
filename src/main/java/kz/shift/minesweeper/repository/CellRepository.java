package kz.shift.minesweeper.repository;

import kz.shift.minesweeper.model.Cell;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CellRepository extends JpaRepository<Cell, Long> {
}
