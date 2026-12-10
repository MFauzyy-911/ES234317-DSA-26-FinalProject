/**
 * ES234317-Algorithm and Data Structures
 * Semester Ganjil, 2026/2027
 * Group Capstone Project
 * Group #4
 * 1 - 5026251011 - Muhammad Fauzy Setia Nugraha (MFauzyy-911)
 * 2 - 5026251035 - I Made Agastya Dwiva Kriswana (agastyadwivak-cpu)
 * 3 - 5026251179 - Jonathan J. S. Pamunsu (fleuryss)
 */
package maze;

import java.util.List;

public final class Maze {
    private final List<String> rows;
    private final Cell start;
    private final Cell exit;

    public Maze(String... lines) {
        rows = List.of(lines);
        if (rows.isEmpty() || rows.get(0).isEmpty()) {
            throw new IllegalArgumentException("Supply a non-empty map.");
        }
        Cell s = null;
        Cell e = null;
        for (int r = 0; r < height(); r++) {
            String line = rows.get(r);
            if (line.length() != width() || !line.matches("[.#SE]+")) {
                throw new IllegalArgumentException("Check row widths and map symbols.");
            }
            for (int c = 0; c < width(); c++) {
                char symbol = line.charAt(c);
                if (symbol == 'S') {
                    if (s != null) throw new IllegalArgumentException("Multiple starts.");
                    s = new Cell(r, c);
                }
                if (symbol == 'E') {
                    if (e != null) throw new IllegalArgumentException("Multiple exits.");
                    e = new Cell(r, c);
                }
            }
        }
        if (s == null || e == null) throw new IllegalArgumentException("Require S and E.");
        start = s;
        exit = e;
    }

    public int height() { return rows.size(); }
    public int width() { return rows.get(0).length(); }
    public Cell start() { return start; }
    public Cell exit() { return exit; }

    public boolean open(Cell p) {
        return p.row() >= 0 && p.row() < height() && p.col() >= 0 && p.col() < width()
                && rows.get(p.row()).charAt(p.col()) != '#';
    }

    /**
    * Legal destinations one move from an open cell.
    * Fixed order: UP, DOWN, LEFT, RIGHT. A wall or out-of-bounds origin has no
    * neighbours. Because open() is symmetric, every edge works in both directions.
    */
    public List<Cell> neighbours(Cell p) {
        if (!open(p)) { 
            return List.of(); 
        }

        List<Cell> result = new java.util.ArrayList<>();

        Cell top = new Cell(p.row() - 1, p.col());
        if (open(top)) {
            result.add(top);
        }
        Cell bottom = new Cell(p.row() + 1, p.col());
        if (open(bottom)) {
            result.add(bottom);
        }
        Cell left = new Cell(p.row(), p.col() - 1);
        if (open(left)) {
            result.add(left);
        }
        Cell right = new Cell(p.row(), p.col() + 1);
        if (open(right)) {
            result.add(right);
        }
        return result;
    }
}
