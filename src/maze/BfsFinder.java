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

import java.util.*;

public final class BfsFinder implements PathFinder {
    @Override
    public List<Cell> path(Maze maze, Cell from, Cell to) {
        if (!maze.open(from) || !maze.open(to)) return List.of();

        Queue<Cell> frontier = new ArrayDeque<>();
        Map<Cell, Cell> parent = new HashMap<>();

        frontier.add(from);
        parent.put(from, null);

        while (!frontier.isEmpty()) {
            Cell current = frontier.poll();
            if (current.equals(to)) break;

            for (Cell next : maze.neighbours(current)) {
                if (!parent.containsKey(next)) {
                    parent.put(next, current);
                    frontier.add(next);
                }
            }
        }

        if (!parent.containsKey(to)) return List.of();

        List<Cell> route = new ArrayList<>();
        for (Cell step = to; step != null; step = parent.get(step)) {
            route.add(step);
        }
        Collections.reverse(route);
        return route;
    }
}