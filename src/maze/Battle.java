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
import javax.swing.*;
import javax.swing.border.*;

/** Mode 2 pemain: layar terbagi, peta sama, P1 WASD (hint Q), P2 panah (hint /). */
final class Battle extends JPanel {
    private final JFrame frame;
    private final Ship[] ships;
    private final GameState[] game = new GameState[2];
    private final MazeApp.SpaceBoard[] board = new MazeApp.SpaceBoard[2];
    private final JLabel[] info = new JLabel[2];
    private final JButton[] hint = new JButton[2];
    private final int[] hints = new int[2];
    private final JLabel clock = Theme.label("", 26, Theme.GOLD, true);
    private final int limit;
    private boolean live, over;
    private long startNanos;
    private final Timer timer = new Timer(100, e -> tick());
    private final Timer popup = new Timer(700, e -> showResult());

    Battle(JFrame frame, Ship p1, Ship p2, int limitSeconds) {
        super(new BorderLayout(12, 12));
        this.frame = frame;
        ships = new Ship[]{p1, p2};
        limit = limitSeconds;
        setBorder(new EmptyBorder(14, 18, 14, 18));
        popup.setRepeats(false);
        Maze maze = new MazeGenerator().generate(3);
        JPanel split = new JPanel(new GridLayout(1, 2, 18, 0));
        split.setOpaque(false);
        for (int i = 0; i < 2; i++) {
            int p = i;
            game[i] = new GameState(maze, new BfsFinder());
            board[i] = new MazeApp.SpaceBoard(game[i], ships[i]);
            board[i].setPreferredSize(new Dimension(560, 500));
            info[i] = Theme.label("", 14, Theme.IVORY, false);
            hint[i] = button("", () -> hint(p));
            JPanel wrap = new JPanel(new BorderLayout());
            wrap.setBorder(new LineBorder(Theme.LINE));
            wrap.setOpaque(false);
            wrap.add(board[i]);
            JPanel side = new JPanel(new BorderLayout(0, 8));
            side.setOpaque(false);
            side.add(info[i], BorderLayout.NORTH);
            side.add(wrap, BorderLayout.CENTER);
            side.add(hint[i], BorderLayout.SOUTH);
            split.add(side);
        }
        bind("W", 0, -1, 0); bind("S", 0, 1, 0); bind("A", 0, 0, -1); bind("D", 0, 0, 1);
        bind("UP", 1, -1, 0); bind("DOWN", 1, 1, 0); bind("LEFT", 1, 0, -1); bind("RIGHT", 1, 0, 1);
        key("Q", () -> hint(0));
        key("SLASH", () -> hint(1));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        bar.setOpaque(false);
        bar.add(button("Restart", () -> { if (confirm("Ulangi ronde di peta yang sama?")) restart(); }));
        bar.add(button("Menu utama", () -> { if (confirm("Keluar ke menu utama?")) MazeApp.showMenu(frame); }));
        add(clock, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(bar, BorderLayout.SOUTH);
        restart();
        timer.start();
    }

    @Override protected void paintComponent(Graphics g) { Theme.sky(g, getWidth(), getHeight()); }
    @Override public void removeNotify() { timer.stop(); popup.stop(); super.removeNotify(); }

    private JButton button(String text, Runnable action) {
        JButton b = Theme.button(text);
        b.setFocusable(false);
        b.addActionListener(e -> action.run());
        return b;
    }

    private void key(String key, Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed " + key), key);
        getActionMap().put(key, new AbstractAction() {
            public void actionPerformed(ActionEvent e) { action.run(); }
        });
    }

    private void bind(String k, int i, int dr, int dc) {
        key(k, () -> {
            if (!live || over || board[i].isAnimating() || game[i].won()) return;
            Sound.activity();
            Cell before = game[i].player();
            if (game[i].move(dr, dc)) {
                board[i].dismissHint();
                board[i].startMove(before, game[i].player(), dr, dc, null);
                Sound.step();
            } else {
                board[i].bump(dr, dc);
                Sound.bump();
            }
        });
    }

    private void hint(int i) {
        if (!live || over || hints[i] == 0 || game[i].won()) return;
        Sound.activity();
        board[i].setHintRoute(game[i].route());
        hints[i]--;
        Sound.hint();
        tick();
    }

    /** Jam permainan berhenti selama dialog konfirmasi terbuka. */
    private boolean confirm(String question) {
        long since = System.nanoTime();
        timer.stop();
        popup.stop();
        for (GameState g : game) g.tracker().pause();
        boolean yes = Theme.dialog(this, "Jeda", Theme.label(question, 14, Theme.IVORY, false), "Ya", "Batal") == 0;
        startNanos += System.nanoTime() - since;
        if (!over) for (GameState g : game) g.tracker().resume();
        else if (!yes) popup.start();
        timer.start();
        return yes;
    }

    private void restart() {
        popup.stop();
        for (int i = 0; i < 2; i++) {
            game[i].reset();
            board[i].reset();
            hints[i] = 2;
        }
        live = over = false;
        startNanos = System.nanoTime() + 3_000_000_000L;
        tick();
    }

    private void tick() {
        double elapsed = (System.nanoTime() - startNanos) / 1e9;
        if (!live && elapsed >= 0) {
            for (GameState g : game) g.reset();   // waktu mulai bersamaan
            live = true;
        }
        int left = (int) Math.max(0, Math.ceil(limit - Math.max(0, elapsed)));
        clock.setText(!live ? "Bersiap... " + (int) Math.ceil(-elapsed)
                : String.format("%02d:%02d", left / 60, left % 60));
        for (int i = 0; i < 2; i++) {
            info[i].setText("Player " + (i + 1) + "     Langkah " + game[i].moves() + " / "
                    + game[i].tracker().minPossibleMoves() + " min     Waktu "
                    + (live ? game[i].tracker().formattedTimeDetailed() : "00:00.0")
                    + (game[i].won() ? "     FINISH" : ""));
            hint[i].setText("Hint " + (i == 0 ? "[Q]" : "[ / ]") + "  sisa " + hints[i]);
            hint[i].setEnabled(hints[i] > 0);
        }
        if (!live || over) return;
        if (left == 0 || decided(game[0], game[1]) || decided(game[1], game[0])
                || game[0].won() && game[1].won()) {
            over = true;
            for (GameState g : game) g.tracker().pause();
            popup.start();
        }
    }

    /** a sudah finish dan b tidak mungkin lagi menang. */
    private static boolean decided(GameState a, GameState b) {
        return a.won() && !b.won() && b.moves() >= a.moves();
    }

    /** 0 = P1 menang, 1 = P2 menang, -1 = seri. Langkah dulu, lalu waktu. */
    static int winner(boolean won1, int moves1, long ms1, boolean won2, int moves2, long ms2) {
        if (won1 != won2) return won1 ? 0 : 1;
        if (!won1) return -1;
        if (moves1 != moves2) return moves1 < moves2 ? 0 : 1;
        return ms1 == ms2 ? -1 : ms1 < ms2 ? 0 : 1;
    }

    private void showResult() {
        int w = winner(game[0].won(), game[0].moves(), game[0].tracker().elapsedMillis(),
                       game[1].won(), game[1].moves(), game[1].tracker().elapsedMillis());
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.add(card(0, w));
        JSeparator line = new JSeparator(SwingConstants.VERTICAL);
        line.setForeground(Theme.GOLD);
        line.setBackground(Theme.NIGHT);
        line.setPreferredSize(new Dimension(2, 220));
        body.add(Box.createHorizontalStrut(12));
        body.add(line);
        body.add(Box.createHorizontalStrut(12));
        body.add(card(1, w));
        if (w >= 0) Sound.win();
        int pick = Theme.dialog(this, "Hasil battle", body, "Ronde baru", "Menu utama", "Tutup");
        if (pick == 0) MazeApp.show(frame, new Battle(frame, ships[0], ships[1], limit));
        if (pick == 1) MazeApp.showMenu(frame);
    }

    private JPanel card(int i, int w) {
        boolean champ = w == i;
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 4));
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(210, 220));
        p.setBorder(new CompoundBorder(new LineBorder(champ ? Theme.GOLD : Theme.PANEL, 1, true),
                new EmptyBorder(12, 12, 12, 12)));
        p.add(Theme.label(champ ? "\u2605 \u2605 \u2605" : "\u2606", 22, champ ? Theme.GOLD : Theme.MUTED, false));
        p.add(Theme.label(champ ? "Congrats!" : w < 0 && game[i].won() ? "Seri!" : "Nice try!",
                28, champ ? Theme.GOLD : Theme.IVORY, true));
        p.add(Theme.label("Player " + (i + 1), 14, Theme.MUTED, false));
        p.add(Theme.label(game[i].won() ? "Langkah " + game[i].moves() : "Belum sampai planet", 15, Theme.IVORY, false));
        p.add(Theme.label(game[i].won() ? "Waktu " + game[i].tracker().formattedTimeDetailed() : "", 15, Theme.IVORY, false));
        return p;
    }
}