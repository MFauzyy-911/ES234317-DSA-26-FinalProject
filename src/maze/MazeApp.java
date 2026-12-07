package maze;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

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

    private final GameState game;
    private final JLabel[][] tiles;
    private final GridPanel grid;
    private final JLabel movesLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel("Bimbing pemain menuju pintu keluar!", SwingConstants.CENTER);

    // efek teleport
    private Cell fxFrom, fxTo;
    private int fxFrame = -1;
    private Timer fxTimer;
    private static final Color PORTAL_1 = new Color(124, 58, 237);
    private static final Color PORTAL_2 = new Color(167, 139, 250);
    private static final Color PORTAL_3 = new Color(221, 214, 254);

    // hint: cahaya bergerak satu petak lalu tetap berdenyut sampai pemain melangkah
    private static final int MAX_HINTS = 5;               // batas pemakaian hint
    private static final double HINT_TRAVEL_SEC = 0.35;   // lama cahaya bergerak satu petak
    private int hintsLeft = MAX_HINTS;
    private JButton hintButton;
    private Cell hintFrom, hintTarget;
    private double hintProgress = -1;                     // 0..1 saat bergerak
    private double hintPulse;
    private long hintLastNanos;
    private Timer hintTimer;

    private static final Color BG_DARK = new Color(24, 28, 36);
    private static final Color PANEL_BG = new Color(34, 40, 52);
    private static final Color WALL_COLOR = new Color(45, 52, 66);
    private static final Color PATH_COLOR = new Color(236, 242, 248);
    private static final Color PLAYER_COLOR = new Color(0, 180, 216);
    private static final Color EXIT_COLOR = new Color(46, 196, 182);
    private static final Color START_COLOR = new Color(144, 224, 239);
    private static final Color TEXT_PRIMARY = new Color(220, 230, 242);
    private static final Color TEXT_SECONDARY = new Color(170, 185, 200);
    private static final Color BORDER_SUBTLE = new Color(200, 210, 220, 40);

    public MazeApp(GameState game) {
        super(new BorderLayout(16, 16));
        this.game = game;
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        Maze maze = game.maze();
        tiles = new JLabel[maze.height()][maze.width()];

        grid = new GridPanel(maze.height(), maze.width());
        grid.setBackground(BG_DARK);
        for (int r = 0; r < maze.height(); r++) {
            for (int c = 0; c < maze.width(); c++) {
                JLabel tile = new JLabel("", SwingConstants.CENTER);
                tile.setPreferredSize(new Dimension(56, 56));
                tile.setFont(new Font("SansSerif", Font.BOLD, 22));
                tile.setOpaque(true);
                tile.setBorder(new LineBorder(BORDER_SUBTLE, 1));
                tiles[r][c] = tile;
                grid.add(tile);
            }
        }

        JPanel headerBar = new JPanel(new BorderLayout(10, 10));
        headerBar.setBackground(PANEL_BG);
        headerBar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel titleLabel = new JLabel("🎮 MAZE ESCAPE", SwingConstants.LEFT);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);

        JPanel movesCard = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        movesCard.setOpaque(false);
        JLabel movesTitle = new JLabel("Langkah:");
        movesTitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        movesTitle.setForeground(TEXT_SECONDARY);
        movesLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        movesLabel.setForeground(new Color(0, 212, 255));
        movesCard.add(movesTitle);
        movesCard.add(movesLabel);

        headerBar.add(titleLabel, BorderLayout.WEST);
        headerBar.add(movesCard, BorderLayout.EAST);

        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        controlBar.setBackground(PANEL_BG);
        controlBar.setBorder(new EmptyBorder(8, 8, 8, 8));

        direction(controlBar, "▲ Atas", "UP", -1, 0);
        direction(controlBar, "▼ Bawah", "DOWN", 1, 0);
        direction(controlBar, "◀ Kiri", "LEFT", 0, -1);
        direction(controlBar, "▶ Kanan", "RIGHT", 0, 1);

        hintButton = createStyledButton("💡 Hint (" + hintsLeft + ")", new Color(245, 158, 11));
        hintButton.addActionListener(e -> showHint());
        controlBar.add(hintButton);

        JButton reset = createStyledButton("🔄 Restart", new Color(239, 68, 68));
        reset.addActionListener(e -> {
            if (fxTimer != null) fxTimer.stop();
            fxFrom = null; fxTo = null; fxFrame = -1;
            stopHint();
            game.reset();
            hintsLeft = MAX_HINTS;
            updateHintButton();
            draw("Game di-restart. Selamat bermain!");
        });
        controlBar.add(reset);

        JPanel footerBar = new JPanel(new BorderLayout());
        footerBar.setBackground(PANEL_BG);
        footerBar.setBorder(new EmptyBorder(10, 14, 10, 14));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statusLabel.setForeground(TEXT_PRIMARY);
        footerBar.add(statusLabel, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(grid, BorderLayout.CENTER);
        centerPanel.add(controlBar, BorderLayout.SOUTH);

        add(headerBar, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(footerBar, BorderLayout.SOUTH);

        draw("Gunakan Tombol Panah Keyboard atau tombol UI untuk mencapai Exit (🏁)!");
    }

    /** Grid petak yang juga menggambar cahaya hint di atas semua petak. */
    private final class GridPanel extends JPanel {
        GridPanel(int rows, int cols) {
            super(new GridLayout(rows, cols, 4, 4));
        }

        @Override
        protected void paintChildren(Graphics g) {
            super.paintChildren(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            paintHint(g2);
            g2.dispose();
        }
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void direction(JPanel bar, String label, String key, int dr, int dc) {
        Action action = new AbstractAction(label) {
            public void actionPerformed(ActionEvent event) {
                if (game.won()) {
                    draw("🏆 Sudah mencapai pintu keluar! Tekan Restart untuk main lagi.");
                    return;
                }
                Cell before = game.player();
                boolean moved = game.move(dr, dc);
                if (moved) stopHint();   // langkah sukses menghapus marker hint
                if (game.won()) Sound.win(); else if (moved) Sound.step(); else Sound.bump();
                if (moved) startTeleport(before, game.player());
                draw(game.won() ? "🎉 Selamat! Kamu berhasil keluar!" : moved ? "Terus melangkah..." : "⚠️ Menabrak tembok!");
            }
        };
        JButton btn = createStyledButton(label, new Color(59, 130, 246));
        btn.setAction(action);
        btn.setText(label);
        bar.add(btn);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getActionMap().put(key, action);
    }

    private void startTeleport(Cell from, Cell to) {
        if (fxTimer != null) fxTimer.stop();
        fxFrom = from;
        fxTo = to;
        fxFrame = 0;
        fxTimer = new Timer(80, e -> {
            fxFrame++;
            if (fxFrame >= 3) {
                fxTimer.stop();
                fxFrom = null;
                fxTo = null;
                fxFrame = -1;
            }
            draw(statusLabel.getText());
        });
        fxTimer.start();
    }

    private void applyTeleportEffect() {
        if (fxFrom == null || fxTo == null) return;
        JLabel a = tiles[fxFrom.row()][fxFrom.col()];
        JLabel b = tiles[fxTo.row()][fxTo.col()];
        Color[] colors = { PORTAL_1, PORTAL_2, PORTAL_3 };
        Color c = colors[Math.min(fxFrame, 2)];
        a.setText(fxFrame == 0 ? "🌀" : "✨");
        a.setBackground(c);
        a.setForeground(Color.WHITE);
        b.setText(fxFrame == 0 ? "🌀" : fxFrame == 1 ? "✨" : "🧍");
        b.setBackground(c);
        b.setForeground(Color.WHITE);
    }

    // ===== Hint =====

    private void showHint() {
        if (game.won()) {
            draw("🏆 Sudah berada di pintu keluar.");
            return;
        }
        if (hintActive()) {   // marker masih tampil: tidak mengurangi jatah
            draw("💡 Hint masih tampil. Ikuti petak yang bercahaya ke " + directionName(hintFrom, hintTarget) + "!");
            return;
        }
        if (hintsLeft <= 0) {
            draw("🚫 Jatah hint sudah habis!");
            return;
        }
        try {
            List<Cell> route = game.route();
            if (route.size() < 2) {
                draw("Tidak ada jalur ke keluar.");
                return;
            }
            hintsLeft--;
            updateHintButton();
            Sound.hint();
            startHint(route.get(0), route.get(1));   // indeks 1 = langkah berikutnya
            draw("💡 Langkah berikutnya: ke " + directionName(route.get(0), route.get(1))
                    + ". Sisa hint: " + hintsLeft);
        } catch (UnsupportedOperationException unfinished) {
            draw(unfinished.getMessage());
        }
    }

    private void updateHintButton() {
        hintButton.setText("💡 Hint (" + hintsLeft + ")");
        hintButton.setEnabled(hintsLeft > 0);
    }

    private boolean hintActive() { return hintTarget != null; }

    private String directionName(Cell from, Cell to) {
        int dr = to.row() - from.row(), dc = to.col() - from.col();
        if (dr < 0) return "atas";
        if (dr > 0) return "bawah";
        if (dc < 0) return "kiri";
        return "kanan";
    }

    private void startHint(Cell from, Cell target) {
        stopHint();
        hintFrom = from;
        hintTarget = target;
        hintProgress = 0;
        hintPulse = 0;
        hintLastNanos = System.nanoTime();
        hintTimer = new Timer(16, e -> {
            long now = System.nanoTime();
            double dt = Math.min(0.05, (now - hintLastNanos) / 1e9);
            hintLastNanos = now;
            hintPulse += dt;
            hintProgress = Math.min(1.0, hintProgress + dt / HINT_TRAVEL_SEC);
            grid.repaint();
        });
        hintTimer.start();
    }

    private void stopHint() {
        if (hintTimer != null) hintTimer.stop();
        hintFrom = null;
        hintTarget = null;
        hintProgress = -1;
        grid.repaint();
    }

    private Point2D tileCenter(Cell c) {
        Rectangle b = tiles[c.row()][c.col()].getBounds();
        return new Point2D.Double(b.getCenterX(), b.getCenterY());
    }

    private Point2D lerp(Point2D a, Point2D b, double f) {
        return new Point2D.Double(a.getX() + (b.getX() - a.getX()) * f,
                                  a.getY() + (b.getY() - a.getY()) * f);
    }

    private void paintHint(Graphics2D g) {
        if (!hintActive()) return;
        double cell = tiles[0][0].getWidth();
        Point2D a = tileCenter(hintFrom);
        Point2D b = tileCenter(hintTarget);
        double t = hintProgress;
        double eased = 1 - Math.pow(1 - t, 3);   // melambat saat tiba

        // ekor cahaya hanya saat bergerak
        if (t < 1.0) {
            for (int s = 6; s >= 1; s--) {
                double te = Math.max(0, eased - s * 0.08);
                double f = 1.0 - s / 7.0;
                drawOrb(g, lerp(a, b, te), cell * (0.08 + 0.14 * f), f * 0.8);
            }
        }

        // cincin berdenyut di petak tujuan setelah tiba
        double pulse = 0.5 + 0.5 * Math.sin(hintPulse * 6);
        if (t >= 1.0) {
            double rr = cell * (0.34 + 0.05 * pulse);
            g.setColor(new Color(255, 214, 90, (int) (120 + 100 * pulse)));
            g.setStroke(new BasicStroke(3f));
            g.draw(new Ellipse2D.Double(b.getX() - rr, b.getY() - rr, rr * 2, rr * 2));
        }

        // kepala cahaya
        drawOrb(g, lerp(a, b, eased), cell * (0.20 + 0.06 * pulse), 1.0);
    }

    private void drawOrb(Graphics2D g, Point2D pt, double r, double strength) {
        g.setPaint(new RadialGradientPaint(pt, (float) (r * 2),
                new float[]{0f, 1f},
                new Color[]{new Color(255, 214, 90, (int) (210 * strength)), new Color(255, 190, 40, 0)}));
        g.fill(new Ellipse2D.Double(pt.getX() - r * 2, pt.getY() - r * 2, r * 4, r * 4));
        g.setColor(new Color(255, 250, 215, (int) (255 * strength)));
        g.fill(new Ellipse2D.Double(pt.getX() - r * 0.45, pt.getY() - r * 0.45, r * 0.9, r * 0.9));
    }

    // ===== Gambar papan =====

    private void draw(String feedback) {
        Maze maze = game.maze();
        for (int r = 0; r < tiles.length; r++) {
            for (int c = 0; c < tiles[r].length; c++) {
                Cell p = new Cell(r, c);
                JLabel tile = tiles[r][c];
                String mark = p.equals(game.player()) ? "🧍" :
                              p.equals(maze.exit()) ? "🏁" :
                              p.equals(maze.start()) ? "🟢" :
                              maze.open(p) ? "" : "#";
                tile.setText(mark);

                if (p.equals(game.player())) {
                    tile.setBackground(PLAYER_COLOR);
                    tile.setForeground(Color.WHITE);
                } else if (p.equals(maze.exit())) {
                    tile.setBackground(EXIT_COLOR);
                    tile.setForeground(Color.WHITE);
                } else if (p.equals(maze.start())) {
                    tile.setBackground(START_COLOR);
                    tile.setForeground(Color.BLACK);
                } else if (maze.open(p)) {
                    tile.setBackground(PATH_COLOR);
                    tile.setForeground(Color.BLACK);
                } else {
                    tile.setBackground(WALL_COLOR);
                    tile.setForeground(Color.WHITE);
                }
            }
        }
        applyTeleportEffect();
        movesLabel.setText(String.valueOf(game.moves()));
        statusLabel.setText(feedback);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Maze Escape | ES234317");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new MazeApp(new GameState(DEMO, new BfsFinder())));
            frame.pack();
            frame.setLocationByPlatform(true);
            frame.setVisible(true);
        });
    }
}