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

/**
 * Membuat maze acak yang PASTI bisa diselesaikan, makin sulit tiap level.
 *
 *  - Pinggir peta selalu penuh asteroid.
 *  - Algoritma: Randomized DFS (recursive backtracker) dengan stack.
 *    "Ruang" ada di koordinat ganjil (1,3,5,...); sel di antaranya adalah dinding.
 *  - Ruang TENGAH dijadikan satu-satunya gerbang: setiap jalur dari start ke planet
 *    wajib melewati tengah peta.
 *  - Level rendah diberi beberapa jalan pintas; level tinggi peta lebih besar,
 *    tanpa jalan pintas, dan planet ditaruh di ruang terjauh (dihitung dengan BFS).
 */
public final class MazeGenerator {
    /** {baris, kolom, % dinding ekstra yang dijebol, seberapa jauh planet (0..1)} per level. */
    private static final double[][] LEVELS = {
        {11, 11, 0.15, 0.60},   // level 1
        {11, 13, 0.10, 0.70},   // level 2
        {13, 13, 0.06, 0.80},   // level 3
        {13, 15, 0.04, 0.90},   // level 4
        {13, 17, 0.02, 1.00},   // level 5
        {15, 17, 0.00, 1.00},   // level 6
        {15, 19, 0.00, 1.00},   // level 7 dan seterusnya
    };

    private static final int[][] DIRS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    private static final int MAX_TRIES = 300;

    private final Random rnd;
    private final PathFinder finder = new BfsFinder();

    public MazeGenerator() { this(new Random()); }
    public MazeGenerator(Random rnd) { this.rnd = rnd; }

    public Maze generate(int level) {
        double[] cfg = LEVELS[Math.min(level, LEVELS.length) - 1];
        int rows = (int) cfg[0], cols = (int) cfg[1];
        double extraOpen = cfg[2], exitFar = cfg[3];
        int cr = middleRoom(rows), cc = middleRoom(cols);   // ruang tengah (gerbang)

        for (int attempt = 0; attempt < MAX_TRIES; attempt++) {
            char[][] g = new char[rows][cols];
            for (char[] row : g) Arrays.fill(row, '#');     // semua asteroid, termasuk pinggir

            // 1. ukir maze dengan randomized DFS, dimulai dari pojok start
            carve(g, 1, 1);

            // 2. kelompokkan sel kalau ruang tengah ditutup:
            //    sel dengan nomor kelompok berbeda HANYA terhubung lewat tengah
            int[][] comp = components(g, cr, cc);
            int startComp = comp[1][1];

            // 3. jalan pintas hanya di dalam satu kelompok → tengah tetap jadi gerbang wajib
            addLoops(g, comp, extraOpen);

            // 4. start di kiri atas, planet di kelompok lain berdasarkan jarak BFS
            int[] exit = pickExit(g, comp, startComp, exitFar);
            if (exit == null) continue;                     // tengah bukan gerbang, coba lagi
            g[1][1] = 'S';
            g[exit[0]][exit[1]] = 'E';
            Maze maze = toMaze(g);

            // 5. validasi dengan BfsFinder:
            //    a) harus ada jalur, b) kalau tengah ditutup, jalurnya harus hilang
            if (finder.path(maze, maze.start(), maze.exit()).isEmpty()) continue;
            g[cr][cc] = '#';
            Maze blocked = toMaze(g);
            if (!finder.path(blocked, blocked.start(), blocked.exit()).isEmpty()) continue;
            return maze;
        }
        return MazeApp.DEMO; // cadangan (praktis tidak pernah terjadi)
    }

    /** Indeks ruang (ganjil) yang paling dekat dengan tengah. */
    private static int middleRoom(int n) {
        int m = n / 2;
        return (m % 2 == 1) ? m : m - 1;
    }

    /** Randomized DFS memakai stack (tanpa rekursi supaya aman untuk peta besar). */
    private void carve(char[][] g, int sr, int sc) {
        int rows = g.length, cols = g[0].length;
        boolean[][] seen = new boolean[rows][cols];
        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{sr, sc});
        seen[sr][sc] = true;
        g[sr][sc] = '.';

        while (!stack.isEmpty()) {
            int[] cur = stack.peek();
            List<int[]> options = new ArrayList<>();
            for (int[] d : DIRS) {
                int nr = cur[0] + d[0] * 2, nc = cur[1] + d[1] * 2;   // ruang berikutnya (lompat 2)
                if (nr > 0 && nr < rows - 1 && nc > 0 && nc < cols - 1 && !seen[nr][nc]) {
                    options.add(new int[]{nr, nc, d[0], d[1]});
                }
            }
            if (options.isEmpty()) {           // buntu → mundur
                stack.pop();
                continue;
            }
            int[] o = options.get(rnd.nextInt(options.size()));
            g[cur[0] + o[2]][cur[1] + o[3]] = '.';   // jebol dinding di antaranya
            g[o[0]][o[1]] = '.';
            seen[o[0]][o[1]] = true;
            stack.push(new int[]{o[0], o[1]});
        }
    }

    /** BFS untuk memberi nomor kelompok pada setiap sel terbuka, dengan ruang tengah dianggap tertutup. */
    private static int[][] components(char[][] g, int cr, int cc) {
        int rows = g.length, cols = g[0].length;
        int[][] comp = new int[rows][cols];
        for (int[] row : comp) Arrays.fill(row, -1);
        int id = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (g[r][c] == '#' || comp[r][c] >= 0 || (r == cr && c == cc)) continue;
                Deque<int[]> q = new ArrayDeque<>();
                q.add(new int[]{r, c});
                comp[r][c] = id;
                while (!q.isEmpty()) {
                    int[] cur = q.poll();
                    for (int[] d : DIRS) {
                        int nr = cur[0] + d[0], nc = cur[1] + d[1];
                        if (g[nr][nc] != '#' && comp[nr][nc] < 0 && !(nr == cr && nc == cc)) {
                            comp[nr][nc] = id;
                            q.add(new int[]{nr, nc});
                        }
                    }
                }
                id++;
            }
        }
        return comp;
    }

    /** Buka sebagian dinding antar ruang, tapi hanya jika kedua sisinya sekelompok. */
    private void addLoops(char[][] g, int[][] comp, double fraction) {
        if (fraction <= 0) return;
        List<int[]> walls = new ArrayList<>();
        for (int r = 1; r < g.length - 1; r++) {
            for (int c = 1; c < g[0].length - 1; c++) {
                if (g[r][c] != '#') continue;
                int a, b;
                if (r % 2 == 1 && c % 2 == 0) { a = comp[r][c - 1]; b = comp[r][c + 1]; }      // dinding kiri-kanan
                else if (r % 2 == 0 && c % 2 == 1) { a = comp[r - 1][c]; b = comp[r + 1][c]; } // dinding atas-bawah
                else continue;                                                                  // pilar
                if (a >= 0 && a == b) walls.add(new int[]{r, c});
            }
        }
        Collections.shuffle(walls, rnd);
        int count = (int) Math.round(walls.size() * fraction);
        for (int i = 0; i < count; i++) {
            int[] w = walls.get(i);
            g[w[0]][w[1]] = '.';
            comp[w[0]][w[1]] = (w[0] % 2 == 1) ? comp[w[0]][w[1] - 1] : comp[w[0] - 1][w[1]];
        }
    }

    /**
     * BFS dari start untuk jarak ke semua ruang, lalu pilih ruang di kelompok
     * selain kelompok start yang jaraknya sekitar (far × jarak maksimum).
     */
    private int[] pickExit(char[][] g, int[][] comp, int startComp, double far) {
        int rows = g.length, cols = g[0].length;
        int[][] dist = new int[rows][cols];
        for (int[] row : dist) Arrays.fill(row, -1);
        Deque<int[]> q = new ArrayDeque<>();
        q.add(new int[]{1, 1});
        dist[1][1] = 0;
        int max = 0;
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            for (int[] d : DIRS) {
                int nr = cur[0] + d[0], nc = cur[1] + d[1];
                if (g[nr][nc] != '#' && dist[nr][nc] < 0) {
                    dist[nr][nc] = dist[cur[0]][cur[1]] + 1;
                    q.add(new int[]{nr, nc});
                }
            }
        }
        List<int[]> rooms = new ArrayList<>();
        for (int r = 1; r < rows - 1; r += 2) {
            for (int c = 1; c < cols - 1; c += 2) {
                if (dist[r][c] > 0 && comp[r][c] >= 0 && comp[r][c] != startComp) {
                    rooms.add(new int[]{r, c});
                    max = Math.max(max, dist[r][c]);
                }
            }
        }
        if (rooms.isEmpty()) return null;
        int target = (int) Math.round(max * far);
        List<int[]> best = new ArrayList<>();
        int bestDiff = Integer.MAX_VALUE;
        for (int[] p : rooms) {
            int diff = Math.abs(dist[p[0]][p[1]] - target);
            if (diff < bestDiff) { bestDiff = diff; best.clear(); }
            if (diff == bestDiff) best.add(p);
        }
        return best.get(rnd.nextInt(best.size()));
    }

    private static Maze toMaze(char[][] grid) {
        String[] rows = new String[grid.length];
        for (int r = 0; r < grid.length; r++) rows[r] = new String(grid[r]);
        return new Maze(rows);
    }
}