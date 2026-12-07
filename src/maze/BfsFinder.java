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