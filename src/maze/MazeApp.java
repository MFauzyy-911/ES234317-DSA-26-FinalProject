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

    private final GameState game;
    private final SpaceBoard board;
    private final JLabel movesLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel("Bimbing pesawat menuju planet tujuan!", SwingConstants.CENTER);

    private static final Color BG_DARK = new Color(8, 10, 24);
    private static final Color PANEL_BG = new Color(18, 22, 44);
    private static final Color TEXT_PRIMARY = new Color(220, 230, 242);
    private static final Color TEXT_SECONDARY = new Color(160, 175, 205);

    public MazeApp(GameState game) {
        super(new BorderLayout(16, 16));
        this.game = game;
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        board = new SpaceBoard(game.maze());

        JPanel headerBar = new JPanel(new BorderLayout(10, 10));
        headerBar.setBackground(PANEL_BG);
        headerBar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel titleLabel = new JLabel("🚀 MAZE ESCAPE", SwingConstants.LEFT);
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

        JButton ask = createStyledButton("💡 Hint", new Color(245, 158, 11));
        ask.addActionListener(e -> showHint());
        controlBar.add(ask);

        JButton reset = createStyledButton("🔄 Restart", new Color(239, 68, 68));
        reset.addActionListener(e -> {
            game.reset();
            board.reset();
            draw("Game di-restart. Selamat terbang!");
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
        centerPanel.add(board, BorderLayout.CENTER);
        centerPanel.add(controlBar, BorderLayout.SOUTH);

        add(headerBar, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(footerBar, BorderLayout.SOUTH);

        draw("Gunakan tombol panah keyboard atau tombol UI untuk mencapai planet tujuan 🪐");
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
                if (board.isAnimating()) return;
                if (game.won()) {
                    draw("🏆 Sudah mencapai planet tujuan! Tekan Restart untuk main lagi.");
                    return;
                }
                Cell before = game.player();
                boolean moved = game.move(dr, dc);
                if (moved) {
                    board.setHint(null);
                    board.startMove(before, game.player(), dr, dc, () -> {
                        if (game.won()) {
                            Sound.win();
                            draw("🎉 Selamat! Pesawatmu mendarat di planet tujuan!");
                        }
                    });
                    Sound.step();
                    draw("Memasuki portal...");
                } else {
                    board.bump(dr, dc);
                    Sound.bump();
                    draw("⚠️ Terhalang asteroid!");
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

    private void showHint() {
        if (game.won()) {
            draw("🏆 Sudah berada di planet tujuan.");
            return;
        }
        try {
            List<Cell> route = game.route();
            Cell hint = route.size() > 1 ? route.get(1) : null;
            board.setHint(hint);
            Sound.hint();
            draw(hint == null ? "Tidak ada jalur ke planet tujuan." : "Terbang ke titik emas yang berkedip");
        } catch (UnsupportedOperationException unfinished) {
            draw(unfinished.getMessage());
        }
    }

    private void draw(String feedback) {
        movesLabel.setText(String.valueOf(game.moves()));
        statusLabel.setText(feedback);
        board.repaint();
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

    // ------------------------------------------------------------------
    //  Papan permainan: semua digambar manual (tanpa kotak / JLabel)
    // ------------------------------------------------------------------
    private final class SpaceBoard extends JComponent {
        private static final long MOVE_NS = 420_000_000L;
        private static final long BUMP_NS = 180_000_000L;

        private final Maze maze;
        private final long t0 = System.nanoTime();

        private final double[][] stars = new double[160][4];
        private final double[][] rock;
        private final double[][] craters;
        private final double[] baseAngle;
        private final double[] spin;

        private boolean animating;
        private Cell animFrom, animTo;
        private long animStart;
        private Runnable onDone;
        private double heading = 0;
        private Cell hint;
        private long bumpStart;
        private int bumpDr, bumpDc;

        SpaceBoard(Maze maze) {
            this.maze = maze;
            setOpaque(true);
            setPreferredSize(new Dimension(maze.width() * 80, maze.height() * 80));

            Random rnd = new Random(2026);
            for (double[] s : stars) {
                s[0] = rnd.nextDouble();
                s[1] = rnd.nextDouble();
                s[2] = 0.6 + rnd.nextDouble() * 1.8;
                s[3] = rnd.nextDouble() * Math.PI * 2;
            }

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

            Timer timer = new Timer(16, e -> tick());
            timer.setCoalesce(true);
            timer.start();
        }

        boolean isAnimating() { return animating; }

        void setHint(Cell c) { hint = c; }

        void reset() {
            animating = false;
            onDone = null;
            heading = 0;
            hint = null;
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

            if (hint != null) {
                drawHint(g, ox + (hint.col() + 0.5) * cs, oy + (hint.row() + 0.5) * cs, cs, t);
            }

            Cell ex = maze.exit();
            double pcx = ox + (ex.col() + 0.5) * cs, pcy = oy + (ex.row() + 0.5) * cs;
            drawPlanet(g, pcx, pcy, cs, t, game.won());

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
                    drawShip(g, fx, fy, size * (1 - k), heading + k * Math.PI * 3, t);
                } else if (p >= 0.5) {
                    double k = smooth((p - 0.5) / 0.5);
                    drawShip(g, tx, ty, size * k, heading - (1 - k) * Math.PI * 3, t);
                }
            } else {
                Cell pl = game.player();
                double cx = ox + (pl.col() + 0.5) * cs, cy = oy + (pl.row() + 0.5) * cs;
                if (game.won()) {
                    double a = t * 1.8;
                    drawShip(g, cx + Math.cos(a) * cs * 0.42, cy + Math.sin(a) * cs * 0.42,
                             size * 0.7, a + Math.PI, t);
                } else {
                    double bx = 0, by = 0;
                    double q = (now - bumpStart) / (double) BUMP_NS;
                    if (bumpStart != 0 && q < 1) {
                        double off = Math.sin(Math.PI * q) * cs * 0.12;
                        bx = bumpDc * off;
                        by = bumpDr * off;
                    }
                    double bob = Math.sin(t * 2.2) * cs * 0.012;
                    drawShip(g, cx + bx, cy + by + bob, size, heading, t);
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

        private void drawHint(Graphics2D g, double cx, double cy, double cs, double t) {
            double pulse = 0.5 + 0.5 * Math.sin(t * 5);
            double glow = cs * (0.30 + 0.12 * pulse);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) glow,
                    new float[]{0f, 1f}, new Color[]{new Color(255, 200, 40, 200), new Color(255, 200, 40, 0)}));
            g.fill(new Ellipse2D.Double(cx - glow, cy - glow, 2 * glow, 2 * glow));
            double r = cs * (0.10 + 0.03 * pulse);
            g.setColor(new Color(255, 236, 150));
            g.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
            g.setColor(new Color(255, 191, 0, 200));
            g.setStroke(new BasicStroke(2f));
            double rr = cs * (0.20 + 0.08 * pulse);
            g.draw(new Ellipse2D.Double(cx - rr, cy - rr, 2 * rr, 2 * rr));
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

        private void drawShip(Graphics2D g, double cx, double cy, double size, double angle, double t) {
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

            Path2D wing = new Path2D.Double();
            wing.moveTo(0.22, 0.0);
            wing.lineTo(0.78, 0.58);
            wing.lineTo(0.78, 0.78);
            wing.lineTo(0.22, 0.45);
            wing.closePath();
            for (int side = 0; side < 2; side++) {
                g2.setPaint(new GradientPaint(0.2f, 0f, new Color(80, 130, 245), 0.8f, 0.7f, new Color(35, 60, 150)));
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