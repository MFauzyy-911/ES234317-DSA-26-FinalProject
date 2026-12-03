package maze;

import java.util.List;

public final class Checks {
    static void require(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        Maze m = new Maze("S#E", "...");
        GameState g = new GameState(m, new BfsFinder());
        require(!m.open(new Cell(0, 1)), "wall");
        require(!m.open(new Cell(-1, 0)), "boundary");
        require(m.open(m.exit()), "exit is walkable");
        require(g.moves() == 0 && g.player().equals(m.start()), "initial state");
        System.out.println("Supplied model checks passed.");
        if (args.length == 0) return;
        require(m.neighbours(m.start()).equals(List.of(new Cell(1, 0))), "A: neighbours");
        require(!g.move(0, 1) && g.moves() == 0, "B: wall leaves state unchanged");
        require(g.move(1, 0) && g.moves() == 1, "B: legal move");
        neighbourModel();
        movementCases();
        System.out.println("Extra checks for A and B passed.");
        g.reset();
        List<Cell> route = g.route();
        require(route.size() == 5 && route.get(0).equals(m.start())
                && route.get(4).equals(m.exit()), "C: four-step detour");
        System.out.println("First three milestones passed. Add the remaining guide cases.");
    }

    /** Corner, wall, corridor, junction; each edge works in both directions. */
    static void neighbourModel() {
        Maze m = new Maze("S.#", "...", "#.E");
        require(m.neighbours(new Cell(0, 0)).size() == 2, "A: corner has 2 neighbours");
        require(m.neighbours(new Cell(0, 2)).isEmpty(), "A: wall origin is empty");
        require(m.neighbours(new Cell(-1, 0)).isEmpty(), "A: out-of-bounds origin is empty");
        require(m.neighbours(new Cell(1, 1)).size() == 4, "A: junction has 4 neighbours");
        require(m.neighbours(new Cell(2, 1)).size() == 2, "A: bottom-edge cell has 2");
        require(m.neighbours(new Cell(1, 1)).equals(List.of(
                new Cell(0, 1), new Cell(2, 1), new Cell(1, 0), new Cell(1, 2))),
                "A: fixed order UP,DOWN,LEFT,RIGHT");
        for (int r = 0; r < m.height(); r++) {
            for (int c = 0; c < m.width(); c++) {
                Cell a = new Cell(r, c);
                for (Cell b : m.neighbours(a)) {
                    require(m.neighbours(b).contains(a), "A: edge " + a + "-" + b + " works both ways");
                }
            }
        }
    }

    /** Walls, boundaries, diagonals, victory and restart. No BFS needed. */
    static void movementCases() {
        Maze se = new Maze("SE");
        GameState s = new GameState(se, new BfsFinder());
        require(!s.move(0, -1) && s.moves() == 0, "B: left from start has no effect");
        require(!s.move(1, 1) && !s.move(-1, 1) && s.moves() == 0, "B: diagonal attempt has no effect");
        require(!s.move(0, 2) && !s.move(0, 0) && s.moves() == 0, "B: jump or zero move rejected");
        require(s.move(0, 1) && s.won() && s.moves() == 1, "B: right wins in one move");
        require(!s.move(0, -1) && !s.move(0, 1) && s.moves() == 1 && s.won(), "B: moves after victory ignored");
        s.reset();
        require(s.player().equals(se.start()) && s.moves() == 0 && !s.won(),
                "B: restart restores start and zero moves");

        Maze m = new Maze("S#E", "...");
        GameState g = new GameState(m, new BfsFinder());
        require(g.move(1, 0) && g.move(0, 1) && g.move(0, 1) && g.move(-1, 0), "B: walk the four-move detour");
        require(g.won() && g.moves() == 4, "B: detour wins in 4 moves");
    }
}