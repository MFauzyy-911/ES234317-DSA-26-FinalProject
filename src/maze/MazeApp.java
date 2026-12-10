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

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.*;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class MazeApp extends JPanel {
    static final Maze DEMO = new Maze(
        "S..###.#",
        "##.#....",
        "...#.##.",
        ".#....#.",
        "##.#.##.",
        "...#..#E",
        ".###.###",
        "........"
    );

    private GameState game;
    private final MazeGenerator generator = new MazeGenerator();
    private int level = 1;
    private final JLabel levelLabel = new JLabel("1", SwingConstants.CENTER);
    private final SpaceBoard board;
    private final JLabel movesLabel = new JLabel("0", SwingConstants.CENTER);
    private static final int MAX_HINTS = 2;
    private int hintsLeft = MAX_HINTS;
    private JButton hintButton;

    private final JLabel statusLabel = new JLabel("Bimbing pesawat menuju planet tujuan!", SwingConstants.CENTER);

    private static final Color BG_DARK = Theme.NIGHT;
    private static final Color PANEL_BG = new Color(18, 22, 44);
    private static final Color TEXT_PRIMARY = Theme.IVORY;
    private static final Color TEXT_SECONDARY = Theme.MUTED;

    public MazeApp(GameState game) { this(null, game, new Ship(0, new Color(80, 130, 245))); }

    private MazeApp(JFrame frame, GameState game, Ship ship) {
        super(new BorderLayout(16, 16));
        this.game = game;
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        board = new SpaceBoard(game, ship);

        JPanel headerBar = new JPanel(new BorderLayout(10, 10));
        headerBar.setOpaque(false);
        headerBar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel titleLabel = new JLabel("MAZE ESCAPE", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Georgia", Font.PLAIN, 24));
        titleLabel.setForeground(Theme.GOLD);

        JPanel movesCard = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        movesCard.setOpaque(false);
        JLabel movesTitle = new JLabel("Langkah:");
        movesTitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        movesTitle.setForeground(TEXT_SECONDARY);
        movesLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        movesLabel.setForeground(Theme.GOLD);
        JLabel levelTitle = new JLabel("Level:");
        levelTitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        levelTitle.setForeground(TEXT_SECONDARY);
        levelLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        levelLabel.setForeground(Theme.GOLD);
        movesCard.add(levelTitle);
        movesCard.add(levelLabel);
        movesCard.add(Box.createHorizontalStrut(10));
        movesCard.add(movesTitle);
        movesCard.add(movesLabel);

        headerBar.add(titleLabel, BorderLayout.WEST);
        headerBar.add(movesCard, BorderLayout.EAST);

        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        controlBar.setOpaque(false);
        controlBar.setBorder(new EmptyBorder(8, 8, 8, 8));

        direction(controlBar, "▲ Atas", "UP", -1, 0);
        direction(controlBar, "▼ Bawah", "DOWN", 1, 0);
        direction(controlBar, "◀ Kiri", "LEFT", 0, -1);
        direction(controlBar, "▶ Kanan", "RIGHT", 0, 1);

        hintButton = createStyledButton("", new Color(245, 158, 11));
        hintButton.addActionListener(e -> showHint());
        updateHintButton();
        controlBar.add(hintButton);

        JButton reset = createStyledButton("Restart", new Color(239, 68, 68));
        reset.addActionListener(e -> {
            game.reset();
            board.reset();
            hintsLeft = MAX_HINTS;
            updateHintButton();
            draw("Game di-restart. Selamat terbang!");
        });
        controlBar.add(reset);

        JButton next = createStyledButton("Level Baru", new Color(139, 92, 246));
        next.addActionListener(e -> nextLevel());
        controlBar.add(next);

        if (frame != null) {
            JButton menu = createStyledButton("Menu utama", new Color(71, 85, 105));
            menu.addActionListener(e -> {
                if (ask(frame, "Keluar ke menu utama? Progres level akan hilang.", "Keluar", "Batal") == 0) showMenu(frame);
            });
            controlBar.add(menu);
        }
        for (Component b : controlBar.getComponents()) b.setFocusable(false);

        JPanel footerBar = new JPanel(new BorderLayout());
        footerBar.setOpaque(false);
        footerBar.setBorder(new EmptyBorder(10, 14, 10, 14));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statusLabel.setForeground(TEXT_PRIMARY);
        footerBar.add(statusLabel, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(board, BorderLayout.CENTER);
        centerPanel.add(controlBar, BorderLayout.SOUTH);

        add(headerBar, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(footerBar, BorderLayout.SOUTH);

        draw("Gunakan tombol panah keyboard atau tombol UI untuk mencapai planet tujuan ");
    }

    private JButton createStyledButton(String text, Color unused) { return Theme.button(text); }

    private void direction(JPanel bar, String label, String key, int dr, int dc) {
        Action action = new AbstractAction(label) {
            public void actionPerformed(ActionEvent event) {
                if (board.isAnimating()) return;
                Sound.activity();
                if (game.won()) {
                    draw("Sudah mencapai planet tujuan! Tekan Restart untuk main lagi.");
                    return;
                }
                Cell before = game.player();
                boolean moved = game.move(dr, dc);
                if (moved) {
                    board.dismissHint();
                    board.startMove(before, game.player(), dr, dc, () -> {
                        if (game.won()) {
                            Sound.win();
                            draw("Selamat! Pesawatmu mendarat! " + game.tracker().summary() + " Tekan Level Baru untuk lanjut.");
                            SwingUtilities.invokeLater(() -> {
                                if (Theme.dialog(MazeApp.this, "Congrats!", Theme.label(
                                        game.tracker().summary(), 15, Theme.IVORY, false),
                                        "Level baru", "Tutup") == 0) nextLevel();
                            });
                        }
                    });
                    Sound.step();
                    draw("Memasuki portal...");
                } else {
                    board.bump(dr, dc);
                    Sound.bump();
                    draw("Terhalang asteroid!");
                }
            }
        };
        JButton btn = createStyledButton(label, new Color(59, 130, 246));
        btn.setAction(action);
        btn.setText(label);
        bar.add(btn);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getActionMap().put(key, action);
    }

    /** Pindah ke level berikutnya dengan peta acak baru (hanya setelah menang). */
    private void nextLevel() {
        if (board.isAnimating()) return;
        if (!game.won()) {
            draw("Selesaikan level ini dulu sebelum pindah ke level baru!");
            return;
        }
        level++;
        game = new GameState(generator.generate(level), new BfsFinder());
        board.setGame(game);
        hintsLeft = MAX_HINTS;
        updateHintButton();
        draw("Level " + level + "! Peta asteroid baru, temukan jalan ke planet tujuan.");
    }

    private void updateHintButton() {
        hintButton.setText("Hint (" + hintsLeft + ")");
        hintButton.setBackground(hintsLeft > 0 ? new Color(245, 158, 11) : new Color(90, 90, 105));
    }

    private void showHint() {
        if (game.won()) {
            draw("Sudah berada di planet tujuan.");
            return;
        }
        if (hintsLeft <= 0) {
            draw("Hint sudah habis! Tekan Restart untuk mengisi ulang.");
            return;
        }
        try {
            List<Cell> route = game.route();
            if (route.size() < 2) {
                board.setHintRoute(null);
                draw("Tidak ada jalur ke planet tujuan.");
                return;
            }
            board.setHintRoute(route);
            hintsLeft--;
            updateHintButton();
            Sound.hint();
            draw(hintsLeft > 0
                    ? "Ikuti cahaya emas menuju planet tujuan! (sisa hint: " + hintsLeft + ")"
                    : "Ikuti cahaya emas! Ini hint terakhirmu.");
        } catch (UnsupportedOperationException unfinished) {
            draw(unfinished.getMessage());
        }
    }

    private void draw(String feedback) {
        movesLabel.setText(String.valueOf(game.moves()));
        levelLabel.setText(String.valueOf(level));
        statusLabel.setText(feedback);
        movesLabel.setText(game.moves() + " / " + game.tracker().minPossibleMoves() + " min");
        board.repaint();
    }

    private static void showGuide(Component parent) {
        Theme.dialog(parent, "Panduan penerbangan", Theme.label("""
                <html><body style='width:380px'>
                Bawa pesawatmu ke planet tujuan. Asteroid tidak bisa ditembus.<br><br>
                <b style='color:#d6b87a'>1 Player</b><br>
                Gerak dengan tombol panah. Ada 2 hint per level.<br><br>
                <b style='color:#d6b87a'>Battle 2 Player</b><br>
                Player 1: W A S D, hint tombol Q.<br>
                Player 2: tombol panah, hint tombol /.<br>
                Tiap pemain punya 2 hint.<br><br>
                Pemenang adalah yang sampai dengan langkah paling sedikit.
                Kalau sama, waktu tercepat menang.
                </body></html>""", 14, Theme.IVORY, false), "Mengerti");
    }

    private static int ask(Component parent, String question, String... options) {
        return Theme.dialog(parent, "Maze Escape",
                Theme.label(question, 14, Theme.IVORY, false), options);
    }

    /** Menu utama: pilih mode, pesawat, lalu mulai. */
    static void showMenu(JFrame frame) {
        Sound.idle();
        while (true) {
            int mode = ask(frame, "Pilih mode permainan", "1 Player", "Battle 2 Player", "Panduan",
                    frame.isVisible() ? "Kembali" : "Keluar");
            if (mode == 2) { showGuide(frame); continue; }
            if (mode < 0 || mode == 3) {
                if (frame.isVisible()) return;
                System.exit(0);
            }
            Ship p1 = Ship.choose(frame, mode == 0 ? "Pilih pesawat" : "Pesawat Player 1", 0);
            if (p1 == null) continue;
            JPanel panel;
            if (mode == 0) {
                panel = new MazeApp(frame, new GameState(new MazeGenerator().generate(1), new BfsFinder()), p1);
            } else {
                Ship p2 = Ship.choose(frame, "Pesawat Player 2", 1);
                if (p2 == null) continue;
                int time = ask(frame, "Batas waktu permainan", "60 detik", "120 detik", "180 detik");
                if (time < 0) continue;
                panel = new Battle(frame, p1, p2, 60 * (time + 1));
            }
            show(frame, panel);
            return;
        }
    }

    static void show(JFrame frame, JPanel panel) {
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Maze Escape | ES234317");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            Sound.idle();
            showGuide(null);
            showMenu(frame);
        });
    }

    @Override protected void paintComponent(Graphics g) { Theme.sky(g, getWidth(), getHeight()); }

    // ------------------------------------------------------------------
    //  Papan permainan: semua digambar manual (tanpa kotak / JLabel)
    // ------------------------------------------------------------------
    static final class SpaceBoard extends JComponent {
        private static final long MOVE_NS = 420_000_000L;
        private static final long BUMP_NS = 180_000_000L;

        private Maze maze;
        private GameState game;
        private final Ship ship;
        private final Timer timer = new Timer(16, e -> tick());
        private final long t0 = System.nanoTime();

        private final double[][] stars = new double[160][4];
        private final Random rnd = new Random(2026);
        private double[][] rock;
        private double[][] craters;
        private double[] baseAngle;
        private double[] spin;

        private boolean animating;
        private Cell animFrom, animTo;
        private long animStart;
        private Runnable onDone;
        private double heading = 0;
        private List<Cell> hintRoute;
        private double[] hintX, hintY, hintLen;   // jalur halus (satuan sel) + panjang kumulatif
        private double hintTotal;
        private long hintStart;
        private long hintFadeStart;
        private static final long HINT_SEG_NS = 150_000_000L;
        private static final long HINT_HOLD_NS = 700_000_000L;
        private static final long HINT_FADE_NS = 1_300_000_000L;
        private long bumpStart;
        private int bumpDr, bumpDc;

        SpaceBoard(GameState game, Ship ship) {
            this.game = game;
            this.ship = ship;
            this.maze = game.maze();
            setOpaque(true);
            // ukuran papan tetap; ukuran sel menyesuaikan besar peta tiap level
            setPreferredSize(new Dimension(760, 560));

            for (double[] s : stars) {
                s[0] = rnd.nextDouble();
                s[1] = rnd.nextDouble();
                s[2] = 0.6 + rnd.nextDouble() * 1.8;
                s[3] = rnd.nextDouble() * Math.PI * 2;
            }

            buildRocks();

            timer.setCoalesce(true);
        }

        @Override public void addNotify() { super.addNotify(); timer.start(); }
        @Override public void removeNotify() { timer.stop(); super.removeNotify(); }

        void setGame(GameState g) { game = g; setMaze(g.maze()); }

        boolean isAnimating() { return animating; }

        /** Bentuk acak untuk setiap asteroid (dibuat ulang saat ukuran peta berubah). */
        private void buildRocks() {
            int n = maze.width() * maze.height();
            rock = new double[n][12];
            craters = new double[n][9];
            baseAngle = new double[n];
            spin = new double[n];
            for (int i = 0; i < n; i++) {
                for (int k = 0; k < 12; k++) rock[i][k] = 0.78 + rnd.nextDouble() * 0.22;
                for (int k = 0; k < 3; k++) {
                    craters[i][k * 3] = (rnd.nextDouble() - 0.5) * 0.7;
                    craters[i][k * 3 + 1] = (rnd.nextDouble() - 0.5) * 0.7;
                    craters[i][k * 3 + 2] = 0.10 + rnd.nextDouble() * 0.12;
                }
                baseAngle[i] = rnd.nextDouble() * Math.PI * 2;
                spin[i] = (rnd.nextDouble() - 0.5) * 0.3;
            }
        }

        /** Ganti peta (ukuran tetap sama), tampilan asteroid tetap memakai bentuk acak yang sudah ada. */
        void setMaze(Maze m) {
            boolean resized = m.width() * m.height() != maze.width() * maze.height();
            maze = m;
            if (resized) buildRocks();
            reset();
        }

        /** Mulai cahaya penuntun dari posisi pemain sampai planet tujuan. */
        void setHintRoute(List<Cell> route) {
            hintRoute = (route == null || route.size() < 2) ? null : List.copyOf(route);
            hintStart = System.nanoTime();
            hintFadeStart = 0;
            if (hintRoute != null) buildSmoothPath();
        }

        /** Ubah rute kotak-kotak menjadi kurva halus dengan tikungan membulat. */
        private void buildSmoothPath() {
            int n = hintRoute.size();
            double[] px = new double[n], py = new double[n];
            for (int i = 0; i < n; i++) {
                px[i] = hintRoute.get(i).col() + 0.5;
                py[i] = hintRoute.get(i).row() + 0.5;
            }
            Path2D path = new Path2D.Double();
            path.moveTo(px[0], py[0]);
            for (int i = 1; i < n - 1; i++) {
                path.lineTo((px[i - 1] + px[i]) / 2, (py[i - 1] + py[i]) / 2);
                path.quadTo(px[i], py[i], (px[i] + px[i + 1]) / 2, (py[i] + py[i + 1]) / 2);
            }
            path.lineTo(px[n - 1], py[n - 1]);

            java.util.List<double[]> pts = new java.util.ArrayList<>();
            double[] co = new double[6];
            for (PathIterator it = new FlatteningPathIterator(path.getPathIterator(null), 0.002, 12);
                 !it.isDone(); it.next()) {
                it.currentSegment(co);
                pts.add(new double[]{co[0], co[1]});
            }
            int m = pts.size();
            hintX = new double[m];
            hintY = new double[m];
            hintLen = new double[m];
            for (int i = 0; i < m; i++) {
                hintX[i] = pts.get(i)[0];
                hintY[i] = pts.get(i)[1];
                if (i > 0) hintLen[i] = hintLen[i - 1] + Math.hypot(hintX[i] - hintX[i - 1], hintY[i] - hintY[i - 1]);
            }
            hintTotal = hintLen[m - 1];
        }

        /** Redupkan cahaya dengan halus (dipakai saat pemain bergerak). */
        void dismissHint() {
            if (hintRoute == null) return;
            long now = System.nanoTime();
            if (hintFadeStart == 0 || hintFadeStart > now) hintFadeStart = now;
        }

        /** Lama bola melesat: 150 ms per petak, tapi dibatasi 1,2–4 detik agar jalur panjang tidak membosankan. */
        private long hintTravelNs() {
            long t = (long) (hintTotal * HINT_SEG_NS);
            return Math.max(1_200_000_000L, Math.min(4_000_000_000L, t));
        }

        void reset() {
            animating = false;
            onDone = null;
            heading = 0;
            hintRoute = null;
            bumpStart = 0;
        }

        void startMove(Cell from, Cell to, int dr, int dc, Runnable done) {
            animFrom = from;
            animTo = to;
            animStart = System.nanoTime();
            animating = true;
            onDone = done;
            heading = Math.atan2(dc, -dr);
        }

        void bump(int dr, int dc) {
            heading = Math.atan2(dc, -dr);
            bumpDr = dr;
            bumpDc = dc;
            bumpStart = System.nanoTime();
        }

        private void tick() {
            if (animating && System.nanoTime() - animStart >= MOVE_NS) {
                animating = false;
                Runnable r = onDone;
                onDone = null;
                if (r != null) r.run();
            }
            repaint();
        }

        private double smooth(double x) {
            x = Math.max(0, Math.min(1, x));
            return x * x * (3 - 2 * x);
        }

        private double trap(double p, double a, double b, double c, double d) {
            if (p <= a || p >= d) return 0;
            if (p < b) return smooth((p - a) / (b - a));
            if (p <= c) return 1;
            return smooth(1 - (p - c) / (d - c));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            long now = System.nanoTime();
            double t = (now - t0) / 1e9;
            int w = getWidth(), h = getHeight();
            int cols = maze.width(), rows = maze.height();
            double cs = Math.min(w / (double) cols, h / (double) rows);
            double ox = (w - cs * cols) / 2.0, oy = (h - cs * rows) / 2.0;

            paintSpace(g, w, h, t);

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    Cell p = new Cell(r, c);
                    if (!maze.open(p)) continue;
                    double cx = ox + (c + 0.5) * cs, cy = oy + (r + 0.5) * cs;
                    g.setColor(new Color(150, 175, 230, 45));
                    g.fill(new Ellipse2D.Double(cx - 2, cy - 2, 4, 4));
                }
            }
            Cell st = maze.start();
            drawLaunchPad(g, ox + (st.col() + 0.5) * cs, oy + (st.row() + 0.5) * cs, cs, t);

            double[] head = null;
            if (hintRoute != null) head = drawHintTrail(g, ox, oy, cs, t, now);

            Cell ex = maze.exit();
            double pcx = ox + (ex.col() + 0.5) * cs, pcy = oy + (ex.row() + 0.5) * cs;
            drawPlanet(g, pcx, pcy, cs, t, game.won());

            if (head != null) drawHintHead(g, head[0], head[1], cs, t, head[2], head[3]);

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (maze.open(new Cell(r, c))) continue;
                    drawAsteroid(g, r * cols + c, ox + (c + 0.5) * cs, oy + (r + 0.5) * cs, cs, t);
                }
            }

            double size = cs * 0.34;
            if (animating) {
                double p = Math.min(1.0, (now - animStart) / (double) MOVE_NS);
                double fx = ox + (animFrom.col() + 0.5) * cs, fy = oy + (animFrom.row() + 0.5) * cs;
                double tx = ox + (animTo.col() + 0.5) * cs, ty = oy + (animTo.row() + 0.5) * cs;
                drawPortal(g, fx, fy, cs * 0.46, trap(p, 0.0, 0.2, 0.5, 0.8), t);
                drawPortal(g, tx, ty, cs * 0.46, trap(p, 0.35, 0.55, 0.8, 1.0), t);
                if (p < 0.45) {
                    double k = smooth(p / 0.45);
                    drawShip(g, fx, fy, size * (1 - k), heading + k * Math.PI * 3, t, ship);
                } else if (p >= 0.5) {
                    double k = smooth((p - 0.5) / 0.5);
                    drawShip(g, tx, ty, size * k, heading - (1 - k) * Math.PI * 3, t, ship);
                }
            } else {
                Cell pl = game.player();
                double cx = ox + (pl.col() + 0.5) * cs, cy = oy + (pl.row() + 0.5) * cs;
                if (game.won()) {
                    double a = t * 1.8;
                    drawShip(g, cx + Math.cos(a) * cs * 0.42, cy + Math.sin(a) * cs * 0.42,
                             size * 0.7, a + Math.PI, t, ship);
                } else {
                    double bx = 0, by = 0;
                    double q = (now - bumpStart) / (double) BUMP_NS;
                    if (bumpStart != 0 && q < 1) {
                        double off = Math.sin(Math.PI * q) * cs * 0.12;
                        bx = bumpDc * off;
                        by = bumpDr * off;
                    }
                    double bob = Math.sin(t * 2.2) * cs * 0.012;
                    drawShip(g, cx + bx, cy + by + bob, size, heading, t, ship);
                }
            }
            g.dispose();
        }

        private void paintSpace(Graphics2D g, int w, int h, double t) {
            g.setPaint(new GradientPaint(0, 0, new Color(4, 6, 16), 0, h, new Color(16, 9, 38)));
            g.fillRect(0, 0, w, h);

            float r1 = (float) Math.max(w, h) * 0.55f;
            g.setPaint(new RadialGradientPaint(new Point2D.Double(w * 0.78, h * 0.25), r1,
                    new float[]{0f, 1f}, new Color[]{new Color(90, 40, 170, 70), new Color(90, 40, 170, 0)}));
            g.fillRect(0, 0, w, h);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(w * 0.18, h * 0.82), r1,
                    new float[]{0f, 1f}, new Color[]{new Color(20, 110, 190, 60), new Color(20, 110, 190, 0)}));
            g.fillRect(0, 0, w, h);

            for (double[] s : stars) {
                double tw = 0.55 + 0.45 * Math.sin(t * 1.6 + s[3]);
                int a = (int) (60 + 170 * tw);
                g.setColor(new Color(215, 228, 255, Math.min(255, a)));
                g.fill(new Ellipse2D.Double(s[0] * w - s[2] / 2, s[1] * h - s[2] / 2, s[2], s[2]));
            }
        }

        private void drawLaunchPad(Graphics2D g, double cx, double cy, double cs, double t) {
            double r = cs * 0.36;
            Stroke old = g.getStroke();
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                    new float[]{6f, 6f}, (float) (t * 12)));
            g.setColor(new Color(144, 224, 239, 120));
            g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
            g.setStroke(old);
        }

        /** Titik di jalur halus pada jarak d (satuan sel) dari awal. */
        private double[] routePoint(double d, double ox, double oy, double cs) {
            d = Math.max(0, Math.min(hintTotal, d));
            int lo = 0, hi = hintLen.length - 1;
            while (hi - lo > 1) {
                int mid = (lo + hi) >>> 1;
                if (hintLen[mid] <= d) lo = mid; else hi = mid;
            }
            double span = hintLen[hi] - hintLen[lo];
            double f = span <= 0 ? 0 : (d - hintLen[lo]) / span;
            return new double[]{
                ox + (hintX[lo] + (hintX[hi] - hintX[lo]) * f) * cs,
                oy + (hintY[lo] + (hintY[hi] - hintY[lo]) * f) * cs};
        }

        /**
         * Bola cahaya dengan ekor pendek (±2 petak) yang melesat sepanjang rute BFS.
         * Mengembalikan {x, y, alpha, burst} untuk kepala bola, atau null bila sudah selesai.
         */
        private double[] drawHintTrail(Graphics2D g, double ox, double oy, double cs, double t, long now) {
            long travel = hintTravelNs();
            long el = now - hintStart;

            // kapan mulai redup: setelah tiba + jeda, atau lebih cepat bila pemain bergerak
            long fadeAt = hintStart + travel + HINT_HOLD_NS;
            if (hintFadeStart != 0) fadeAt = Math.min(fadeAt, hintFadeStart);
            double alpha = 1.0;
            if (now > fadeAt) alpha = 1.0 - smooth((now - fadeAt) / (double) HINT_FADE_NS);
            if (alpha <= 0.001) {
                hintRoute = null;
                return null;
            }

            // posisi kepala bola; berhenti saat tiba atau saat pemain bergerak
            long stopAt = hintStart + travel;
            if (hintFadeStart != 0) stopAt = Math.min(stopAt, hintFadeStart);
            long moveEl = Math.min(el, stopAt - hintStart);
            double prog = travel == 0 ? 1 : moveEl / (double) travel;
            // ease-in-out: mulai pelan, melaju, lalu melambat saat mendekati planet
            double eased = prog < 0.5 ? 4 * prog * prog * prog : 1 - Math.pow(-2 * prog + 2, 3) / 2;
            double pos = eased * hintTotal;

            // ekor: maksimal 2 petak, mengecil masuk ke bola setelah bola berhenti
            double tailLen = Math.min(2.0, pos);
            if (now > stopAt) tailLen *= 1 - smooth((now - stopAt) / 350_000_000.0);

            if (tailLen > 0.02) {
                int n = 90;
                for (int i = 0; i < n; i++) {
                    double k = i / (double) (n - 1);          // 0 = ujung ekor, 1 = dekat kepala
                    double[] q = routePoint(pos - tailLen * (1 - k), ox, oy, cs);
                    double rGlow = cs * (0.06 + 0.18 * k);
                    int aGlow = (int) (70 * k * alpha);
                    g.setPaint(new RadialGradientPaint(new Point2D.Double(q[0], q[1]), (float) rGlow,
                            new float[]{0f, 1f}, new Color[]{new Color(255, 205, 60, aGlow), new Color(255, 190, 40, 0)}));
                    g.fill(new Ellipse2D.Double(q[0] - rGlow, q[1] - rGlow, 2 * rGlow, 2 * rGlow));
                    double rCore = cs * (0.015 + 0.06 * k);
                    g.setColor(new Color(255, 245, 200, (int) (170 * k * alpha)));
                    g.fill(new Ellipse2D.Double(q[0] - rCore, q[1] - rCore, 2 * rCore, 2 * rCore));
                }
            }

            double[] head = routePoint(pos, ox, oy, cs);

            // riak cahaya saat tiba di planet
            double burst = 0;
            if (el >= travel && (hintFadeStart == 0 || hintFadeStart >= hintStart + travel)) {
                burst = Math.min(1.0, (el - travel) / 600_000_000.0);
            }
            return new double[]{head[0], head[1], alpha, burst};
        }

        private void drawHintHead(Graphics2D g, double cx, double cy, double cs, double t, double alpha, double burst) {
            double pulse = 0.5 + 0.5 * Math.sin(t * 8);
            double glow = cs * (0.34 + 0.08 * pulse);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) glow,
                    new float[]{0f, 1f}, new Color[]{new Color(255, 215, 70, (int) (220 * alpha)), new Color(255, 200, 40, 0)}));
            g.fill(new Ellipse2D.Double(cx - glow, cy - glow, 2 * glow, 2 * glow));
            double r = cs * (0.08 + 0.02 * pulse);
            g.setColor(new Color(255, 252, 230, (int) (255 * alpha)));
            g.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));

            if (burst > 0 && burst < 1) {
                double rr = cs * (0.25 + 0.55 * burst);
                Stroke old = g.getStroke();
                g.setStroke(new BasicStroke((float) Math.max(1.5, cs * 0.04 * (1 - burst))));
                g.setColor(new Color(255, 225, 120, (int) (220 * (1 - burst) * alpha)));
                g.draw(new Ellipse2D.Double(cx - rr, cy - rr, 2 * rr, 2 * rr));
                g.setStroke(old);
            }
        }

        private void drawPlanet(Graphics2D g, double cx, double cy, double cs, double t, boolean won) {
            double r = cs * 0.30;
            double pulse = 0.5 + 0.5 * Math.sin(t * 2);
            double halo = r * (2.0 + 0.25 * pulse + (won ? 0.7 : 0));
            g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) halo,
                    new float[]{0f, 1f}, new Color[]{new Color(60, 230, 205, won ? 150 : 100), new Color(60, 230, 205, 0)}));
            g.fill(new Ellipse2D.Double(cx - halo, cy - halo, 2 * halo, 2 * halo));

            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(cx, cy);
            Ellipse2D disc = new Ellipse2D.Double(-r, -r, 2 * r, 2 * r);

            g2.rotate(-0.38);
            g2.setStroke(new BasicStroke((float) (r * 0.14)));
            g2.setColor(new Color(235, 205, 150, 170));
            g2.draw(new Ellipse2D.Double(-r * 1.7, -r * 0.5, r * 3.4, r));
            g2.rotate(0.38);

            g2.setPaint(new RadialGradientPaint(new Point2D.Double(-r * 0.35, -r * 0.35), (float) (r * 1.5),
                    new float[]{0f, 0.6f, 1f},
                    new Color[]{new Color(160, 255, 235), new Color(30, 160, 195), new Color(8, 40, 95)}));
            g2.fill(disc);
            g2.setClip(disc);
            g2.setColor(new Color(255, 255, 255, 38));
            g2.fill(new Rectangle2D.Double(-r, -r * 0.40, 2 * r, r * 0.18));
            g2.fill(new Rectangle2D.Double(-r, r * 0.10, 2 * r, r * 0.26));
            g2.setClip(null);

            g2.rotate(-0.38);
            g2.setStroke(new BasicStroke((float) (r * 0.14)));
            g2.setColor(new Color(245, 220, 170, 220));
            g2.draw(new Arc2D.Double(-r * 1.7, -r * 0.5, r * 3.4, r, 180, 180, Arc2D.OPEN));
            g2.dispose();
        }

        private void drawAsteroid(Graphics2D g, int idx, double cx, double cy, double cs, double t) {
            double R = cs * 0.54;
            double[] rad = rock[idx];
            int n = rad.length;

            Path2D local = new Path2D.Double();
            for (int i = 0; i < n; i++) {
                double a = 2 * Math.PI * i / n;
                double x = Math.cos(a) * R * rad[i], y = Math.sin(a) * R * rad[i];
                if (i == 0) local.moveTo(x, y); else local.lineTo(x, y);
            }
            local.closePath();

            AffineTransform at = AffineTransform.getTranslateInstance(cx, cy);
            at.rotate(baseAngle[idx] + spin[idx] * t);
            Shape body = at.createTransformedShape(local);

            g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - R * 0.3, cy - R * 0.35), (float) (R * 1.6),
                    new float[]{0f, 0.55f, 1f},
                    new Color[]{new Color(182, 164, 146), new Color(100, 88, 82), new Color(34, 30, 38)}));
            g.fill(body);
            g.setColor(new Color(14, 12, 20, 210));
            g.setStroke(new BasicStroke((float) Math.max(1.2, cs * 0.02)));
            g.draw(body);

            double[] cr = craters[idx];
            for (int k = 0; k < 3; k++) {
                double rr = cr[k * 3 + 2] * R * 2;
                Shape crater = at.createTransformedShape(new Ellipse2D.Double(
                        cr[k * 3] * R - rr / 2, cr[k * 3 + 1] * R - rr / 2, rr, rr));
                g.setColor(new Color(0, 0, 0, 80));
                g.fill(crater);
                g.setColor(new Color(255, 255, 255, 35));
                g.setStroke(new BasicStroke(1f));
                g.draw(crater);
            }
        }

        private void drawPortal(Graphics2D g, double cx, double cy, double r, double open, double t) {
            if (open <= 0.01) return;
            double R = r * open;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(cx, cy);
            g2.setPaint(new RadialGradientPaint(new Point2D.Double(0, 0), (float) R,
                    new float[]{0f, 0.55f, 1f},
                    new Color[]{new Color(10, 0, 30, 240), new Color(110, 60, 255, 175), new Color(0, 220, 255, 0)}));
            g2.fill(new Ellipse2D.Double(-R, -R, 2 * R, 2 * R));
            Color[] ring = {new Color(0, 230, 255, 230), new Color(255, 80, 220, 220), new Color(255, 255, 255, 200)};
            for (int i = 0; i < 3; i++) {
                double rr = R * (0.95 - i * 0.22);
                g2.setStroke(new BasicStroke((float) Math.max(1.5, R * 0.07),
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(ring[i]);
                double a = t * (i % 2 == 0 ? 220 : -300) + i * 70;
                g2.draw(new Arc2D.Double(-rr, -rr, 2 * rr, 2 * rr, a, 240, Arc2D.OPEN));
            }
            g2.dispose();
        }

        static void drawShip(Graphics2D g, double cx, double cy, double size, double angle, double t, Ship ship) {
            if (size < 0.5) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(cx, cy);
            g2.rotate(angle);
            g2.scale(size, size);

            g2.setPaint(new RadialGradientPaint(new Point2D.Double(0, 0), 1.3f,
                    new float[]{0f, 1f}, new Color[]{new Color(0, 220, 255, 70), new Color(0, 220, 255, 0)}));
            g2.fill(new Ellipse2D.Double(-1.3, -1.3, 2.6, 2.6));

            double flick = 0.45 + 0.2 * Math.sin(t * 38) + 0.08 * Math.sin(t * 61);
            Path2D flame = new Path2D.Double();
            flame.moveTo(-0.14, 0.45);
            flame.quadTo(0, 0.45 + flick * 1.4, 0.14, 0.45);
            flame.closePath();
            g2.setPaint(new GradientPaint(0f, 0.45f, new Color(255, 230, 120, 240),
                    0f, (float) (0.45 + flick), new Color(255, 90, 0, 0)));
            g2.fill(flame);

            if (ship.shape() == 2) {   // UFO: piring + kubah
                g2.setColor(ship.color());
                g2.fill(new Ellipse2D.Double(-0.85, -0.25, 1.7, 0.7));
                g2.setColor(new Color(190, 250, 255));
                g2.fill(new Ellipse2D.Double(-0.38, -0.55, 0.76, 0.65));
                g2.setColor(Color.WHITE);
                for (int i = -2; i <= 2; i++) g2.fill(new Ellipse2D.Double(i * 0.3 - 0.07, 0.16, 0.14, 0.14));
                g2.dispose();
                return;
            }
            if (ship.shape() == 1) {   // jet delta
                Path2D delta = new Path2D.Double();
                delta.moveTo(0, -0.95);
                delta.lineTo(0.85, 0.65);
                delta.lineTo(0, 0.35);
                delta.lineTo(-0.85, 0.65);
                delta.closePath();
                g2.setColor(ship.color());
                g2.fill(delta);
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(-0.11, -0.45, 0.22, 0.45));
                g2.dispose();
                return;
            }

            Path2D wing = new Path2D.Double();
            wing.moveTo(0.22, 0.0);
            wing.lineTo(0.78, 0.58);
            wing.lineTo(0.78, 0.78);
            wing.lineTo(0.22, 0.45);
            wing.closePath();
            for (int side = 0; side < 2; side++) {
                g2.setPaint(new GradientPaint(0.2f, 0f, ship.color(), 0.8f, 0.7f, ship.color().darker().darker()));
                g2.fill(wing);
                g2.setColor(new Color(10, 20, 60));
                g2.setStroke(new BasicStroke(0.04f));
                g2.draw(wing);
                g2.scale(-1, 1);
            }

            Path2D body = new Path2D.Double();
            body.moveTo(0, -0.9);
            body.curveTo(0.28, -0.5, 0.30, 0.10, 0.22, 0.45);
            body.lineTo(-0.22, 0.45);
            body.curveTo(-0.30, 0.10, -0.28, -0.5, 0, -0.9);
            body.closePath();
            g2.setPaint(new LinearGradientPaint(-0.3f, 0f, 0.3f, 0f, new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(165, 180, 205), new Color(247, 249, 255), new Color(140, 155, 185)}));
            g2.fill(body);
            g2.setColor(new Color(10, 20, 60));
            g2.setStroke(new BasicStroke(0.04f));
            g2.draw(body);

            g2.setPaint(new GradientPaint(0f, -0.5f, new Color(190, 250, 255), 0f, 0f, new Color(0, 130, 200)));
            g2.fill(new Ellipse2D.Double(-0.10, -0.50, 0.20, 0.36));
            g2.dispose();
        }
    }
}