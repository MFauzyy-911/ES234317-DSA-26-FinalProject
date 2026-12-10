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
import java.util.Objects;

/**
 * Melacak waktu bermain, jumlah langkah minimal yang mungkin (via BFS),
 * serta menghitung skor pemain berdasarkan efisiensi pergerakan.
 */
public final class ScoreTracker {
    public static final int BASE_SCORE = 1000;
    public static final int MIN_SCORE = 100;
    public static final int MAX_TIME_BONUS = 200;

    private Maze maze;
    private final PathFinder shortestPathFinder;

    private int minPossibleMoves;
    private int moves;

    private long startTimeNanos;
    private long accumulatedNanos;
    private boolean running;
    private boolean completed;

    /**
     * Membuat ScoreTracker dengan BfsFinder bawaan untuk menjamin
     * perhitungan rute terpendek (minimal move) pada layout maze apa pun.
     */
    public ScoreTracker(Maze maze) {
        this(maze, new BfsFinder());
    }

    /**
     * Membuat ScoreTracker dengan PathFinder kustom.
     */
    public ScoreTracker(Maze maze, PathFinder shortestPathFinder) {
        this.maze = Objects.requireNonNull(maze, "Maze tidak boleh null");
        this.shortestPathFinder = Objects.requireNonNull(shortestPathFinder, "PathFinder tidak boleh null");
        reset();
    }

    /**
     * Mereset waktu, langkah, dan menghitung ulang minimal move untuk maze saat ini.
     */
    public void reset() {
        this.minPossibleMoves = computeMinPossibleMoves(this.maze);
        this.moves = 0;
        this.accumulatedNanos = 0L;
        this.startTimeNanos = System.nanoTime();
        this.running = true;
        this.completed = false;
    }

    /**
     * Memperbarui maze (misalnya saat layout maze di-randomize) lalu mereset tracker.
     */
    public void reset(Maze newMaze) {
        this.maze = Objects.requireNonNull(newMaze, "Maze baru tidak boleh null");
        reset();
    }

    /**
     * Menghitung jumlah langkah minimal dari S ke E menggunakan PathFinder.
     * Mengembalikan -1 jika tidak ada jalur valid menuju pintu keluar.
     */
    private int computeMinPossibleMoves(Maze targetMaze) {
        List<Cell> shortestPath = shortestPathFinder.path(targetMaze, targetMaze.start(), targetMaze.exit());
        if (shortestPath == null || shortestPath.isEmpty()) {
            return -1;
        }
        // shortestPath memuat titik awal (S) dan tujuan (E), sehingga jumlah langkah = size - 1
        return Math.max(0, shortestPath.size() - 1);
    }

    /**
     * Dipanggil setiap kali pemain berhasil melakukan 1 langkah valid.
     */
    public void recordMove() {
        if (completed) return;
        if (!running) {
            resume();
        }
        moves++;
    }

    /**
     * Menyinkronkan jumlah langkah langsung dari GameState jika diperlukan.
     */
    public void syncMoves(int currentMoves) {
        if (completed) return;
        this.moves = Math.max(0, currentMoves);
    }

    /**
     * Menghentikan timer saat pemain berhasil mencapai planet tujuan (menang).
     */
    public void finish() {
        if (completed) return;
        if (running) {
            accumulatedNanos += System.nanoTime() - startTimeNanos;
            running = false;
        }
        completed = true;
    }

    /**
     * Menjeda penghitungan waktu bermain.
     */
    public void pause() {
        if (running && !completed) {
            accumulatedNanos += System.nanoTime() - startTimeNanos;
            running = false;
        }
    }

    /**
     * Melanjutkan penghitungan waktu bermain setelah dijeda.
     */
    public void resume() {
        if (!running && !completed) {
            startTimeNanos = System.nanoTime();
            running = true;
        }
    }

    /**
     * Mengembalikan jumlah langkah minimal yang mungkin pada layout maze aktif.
     * Bernilai -1 apabila maze tidak memiliki jalan keluar.
     */
    public int minPossibleMoves() {
        return minPossibleMoves;
    }

    /**
     * Berguna untuk memvalidasi hasil randomizer maze agar dipastikan bisa diselesaikan.
     */
    public boolean isSolvable() {
        return minPossibleMoves >= 0;
    }

    public int moves() {
        return moves;
    }

    public boolean isCompleted() {
        return completed;
    }

    /**
     * Selisih langkah berlebih di atas jumlah langkah minimal yang mungkin.
     */
    public int extraMoves() {
        if (minPossibleMoves < 0) return 0;
        return Math.max(0, moves - minPossibleMoves);
    }

    /**
     * Persentase efisiensi langkah pemain (100% jika selesai dalam minimal move).
     */
    public double efficiencyPercent() {
        if (minPossibleMoves <= 0) return 0.0;
        if (moves <= minPossibleMoves) return 100.0;
        return (minPossibleMoves * 100.0) / moves;
    }

    /**
     * Total waktu bermain dalam milidetik.
     */
    public long elapsedMillis() {
        long totalNanos = accumulatedNanos;
        if (running) {
            totalNanos += System.nanoTime() - startTimeNanos;
        }
        return totalNanos / 1_000_000L;
    }

    /**
     * Total waktu bermain dalam detik.
     */
    public double elapsedSeconds() {
        return elapsedMillis() / 1000.0;
    }

    /**
     * Format waktu bermain MM:SS (contoh: "00:18").
     */
    public String formattedTime() {
        long totalSeconds = elapsedMillis() / 1000L;
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        return String.format("%02d:%02d", minutes, seconds);
    }

    /**
     * Format waktu bermain MM:SS.d dengan sepersepuluh detik (contoh: "00:18.4").
     */
    public String formattedTimeDetailed() {
        long millis = elapsedMillis();
        long totalSeconds = millis / 1000L;
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        long tenths = (millis % 1000L) / 100L;
        return String.format("%02d:%02d.%d", minutes, seconds, tenths);
    }

    /**
     * Menghitung skor utama berdasarkan jumlah langkah dibandingkan minimal move.
     * - Selesai tepat di minimal move (atau kurang) -> BASE_SCORE (1000).
     * - Setiap langkah tambahan mengurangi skor secara proporsional terhadap ukuran maze.
     * - Skor tidak akan turun di bawah MIN_SCORE (100) selama maze valid.
     */
    public int moveScore() {
        if (!isSolvable()) return 0;

        int extra = extraMoves();
        if (extra == 0) {
            return BASE_SCORE;
        }

        // Penalti per langkah ekstra disesuaikan secara dinamis dengan minPossibleMoves
        // agar tetap adil untuk maze acak berukuran kecil maupun besar.
        double penaltyPerExtraMove = (double) BASE_SCORE / (Math.max(1, minPossibleMoves) * 2.0);
        int rawScore = (int) Math.round(BASE_SCORE - (extra * penaltyPerExtraMove));
        return Math.max(MIN_SCORE, rawScore);
    }

    /**
     * Bonus kecepatan waktu (maksimal 200 poin) relatif terhadap target waktu maze.
     */
    public int timeBonus() {
        if (!isSolvable()) return 0;
        double targetSeconds = Math.max(5.0, minPossibleMoves * 1.2);
        double elapsed = elapsedSeconds();
        if (elapsed <= targetSeconds) {
            return MAX_TIME_BONUS;
        }
        double overTime = elapsed - targetSeconds;
        int bonus = (int) Math.round(MAX_TIME_BONUS - (overTime * 5.0));
        return Math.max(0, bonus);
    }

    /**
     * Skor gabungan (skor efisiensi langkah + bonus kecepatan waktu).
     */
    public int totalScore() {
        return moveScore() + timeBonus();
    }

    /**
     * Ringkasan siap tampil untuk status bar atau dialog kemenangan.
     */
    public String summary() {
        return String.format(
            "Skor: %d | Langkah: %d/%d min | Waktu: %s",
            moveScore(), moves, Math.max(0, minPossibleMoves), formattedTime()
        );
    }
}
