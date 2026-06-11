package com.kou.wordcrush.game;

/**
 * A single cell coordinate on the game grid.
 *
 * This is a "value object" — its identity is its data.
 * Two Positions with the same row+col are interchangeable.
 *
 * It is immutable on purpose: once created, it never changes.
 * That makes it safe to share, store in HashSets, and pass around
 * without worrying about who might mutate it.
 */
public final class Position {

    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }

    /** Two Positions are equal if their row and col both match. */
    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Position)) return false;
        Position p = (Position) other;
        return this.row == p.row && this.col == p.col;
    }

    /** Required whenever you override equals — keeps HashSet/HashMap working. */
    @Override
    public int hashCode() {
        return 31 * row + col;
    }

    /** Helpful when debugging: System.out.println(pos) reads "(2, 5)". */
    @Override
    public String toString() {
        return "(" + row + ", " + col + ")";
    }
}
