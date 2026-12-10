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

public final class GameState {
    private final Maze maze;
    private final PathFinder finder;
    private final ScoreTracker tracker;
    private Cell player;
    private int moves;

    public GameState(Maze maze, PathFinder finder) {
        this.maze = maze;
        this.finder = finder;
        this.tracker = new ScoreTracker(maze);
        reset();
    }
    public ScoreTracker tracker() { 
        return tracker;
    }

    public Maze maze() { return maze; }
    public Cell player() { return player; }
    public int moves() { return moves; }
    public boolean won() { return player.equals(maze.exit()); }

    public void reset() {
        player = maze.start();
        moves = 0;
        if (tracker != null) tracker.reset();
    }

    /** Return true only when the move is applied. */
    public boolean move(int dr, int dc) {
        if (won()) return false;
        if (Math.abs(dr) + Math.abs(dc) != 1) return false;
        Cell destination = player.offset(dr, dc);
        if (!maze.neighbours(player).contains(destination)) return false;
        player = destination;
        moves++;
        tracker.recordMove();
        if (won()) {
            tracker.finish(); // hentikan waktu saat mencapai E
        }
        return true;
    }   

    public List<Cell> route() { return finder.path(maze, player, maze.exit()); }
}