package kz.shift.minesweeper.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cells")
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
public class Cell {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Column(name = "row", nullable = false)
    private int row;

    @Column(name = "col", nullable = false)
    private int col;

    @Column(name = "mine", nullable = false)
    private boolean mine;

    @Column(name = "revealed", nullable = false)
    private boolean revealed;

    @Column(name = "flagged", nullable = false)
    private boolean flagged;

    @Column(name = "adjacent_mines", nullable = false)
    private int adjacentMines;

    public Cell(int row, int col, boolean mine, boolean revealed, boolean flagged, int adjacentMines) {
        this.row = row;
        this.col = col;
        this.mine = mine;
        this.revealed = revealed;
        this.flagged = flagged;
        this.adjacentMines = adjacentMines;
    }
}
