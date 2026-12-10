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

public interface PathFinder {
    /** Both endpoints are open. Include both endpoints; empty means unreachable. */
    List<Cell> path(Maze maze, Cell from, Cell to);
}
