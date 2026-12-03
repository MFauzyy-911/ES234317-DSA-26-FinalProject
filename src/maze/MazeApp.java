package maze;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public final class MazeApp extends JPanel {
    static final Maze DEMO = new Maze(
        "S..#...",
        ".#.#.#.",
        "...#.#.",
        ".#...#E",
        "......."
    );

    private final GameState game;
    private final JLabel[][] tiles;
    private final JLabel movesLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel("Bimbing pemain menuju pintu keluar!", SwingConstants.CENTER);
    private Cell hint;

    private static final Color BG_DARK = new Color(24, 28, 36);
    private static final Color PANEL_BG = new Color(34, 40, 52);
    private static final Color WALL_COLOR = new Color(45, 52, 66);
    private static final Color PATH_COLOR = new Color(236, 242, 248);
    private static final Color PLAYER_COLOR = new Color(0, 180, 216);
    private static final Color EXIT_COLOR = new Color(46, 196, 182);
    private static final Color START_COLOR = new Color(144, 224, 239);
    private static final Color HINT_COLOR = new Color(255, 191, 0);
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

        JPanel grid = new JPanel(new GridLayout(maze.height(), maze.width(), 4, 4));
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

        JButton ask = createStyledButton("💡 Hint", new Color(245, 158, 11));
        ask.addActionListener(e -> showHint());
        controlBar.add(ask);

        JButton reset = createStyledButton("🔄 Restart", new Color(239, 68, 68));
        reset.addActionListener(e -> {
            game.reset();
            hint = null;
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
                boolean moved = game.move(dr, dc);
                if (moved) hint = null;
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

    private void showHint() {
        if (game.won()) {
            draw("🏆 Sudah berada di pintu keluar.");
            return;
        }
        try {
            List<Cell> route = game.route();
            hint = route.size() > 1 ? route.get(1) : null;
            draw(hint == null ? "Tidak ada jalur ke keluar." : "Coba ubin yang ditandai +");
        } catch (UnsupportedOperationException unfinished) {
            draw(unfinished.getMessage());
        }
    }

    private void draw(String feedback) {
        Maze maze = game.maze();
        for (int r = 0; r < tiles.length; r++) {
            for (int c = 0; c < tiles[r].length; c++) {
                Cell p = new Cell(r, c);
                JLabel tile = tiles[r][c];
                String mark = p.equals(game.player()) ? "🧍" :
                              p.equals(hint) ? "+" :
                              p.equals(maze.exit()) ? "🏁" :
                              p.equals(maze.start()) ? "🟢" :
                              maze.open(p) ? "" : "#";
                tile.setText(mark);

                if (p.equals(game.player())) {
                    tile.setBackground(PLAYER_COLOR);
                    tile.setForeground(Color.WHITE);
                } else if (p.equals(hint)) {
                    tile.setBackground(HINT_COLOR);
                    tile.setForeground(Color.BLACK);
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