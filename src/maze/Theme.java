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
import java.util.Random;
import javax.swing.*;
import javax.swing.border.*;

/** Gaya bersama: navy angkasa, emas champagne, tombol membulat, dan dialog. */
final class Theme {
    static final Color NIGHT = new Color(7, 9, 20), PANEL = new Color(16, 20, 40),
            GOLD = new Color(214, 184, 122), IVORY = new Color(238, 234, 224),
            MUTED = new Color(142, 148, 172), LINE = new Color(214, 184, 122, 90);

    static JLabel label(String text, int size, Color color, boolean title) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font(title ? "Georgia" : "Segoe UI", Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }

    static void sky(Graphics g0, int w, int h) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setPaint(new GradientPaint(0, 0, NIGHT, w, h, new Color(24, 18, 48)));
        g.fillRect(0, 0, w, h);
        Random r = new Random(7);
        for (int i = 0; i < w * h / 4000; i++) {
            g.setColor(new Color(240, 232, 210, 40 + r.nextInt(130)));
            int s = r.nextInt(12) == 0 ? 2 : 1;
            g.fillRect(r.nextInt(w), r.nextInt(h), s, s);
        }
        g.dispose();
    }

    static JButton button(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean hot = getModel().isRollover() && isEnabled();
                g.setColor(hot ? GOLD : PANEL);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                g.setColor(LINE);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                g.setColor(hot ? NIGHT : isEnabled() ? IVORY : MUTED);
                g.setFont(getFont());
                FontMetrics m = g.getFontMetrics();
                g.drawString(getText(), (getWidth() - m.stringWidth(getText())) / 2,
                        (getHeight() - m.getHeight()) / 2 + m.getAscent());
                g.dispose();
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
        b.setContentAreaFilled(false);
        b.setRolloverEnabled(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Dialog bertema. Mengembalikan indeks tombol, atau -1 bila ditutup dengan Esc. */
    static int dialog(Component parent, String title, JComponent body, String... options) {
        Window owner = parent == null ? null
                : parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        JPanel root = new JPanel(new BorderLayout(0, 20)) {
            @Override protected void paintComponent(Graphics g) { sky(g, getWidth(), getHeight()); }
        };
        root.setBorder(new CompoundBorder(new LineBorder(GOLD), new EmptyBorder(22, 30, 22, 30)));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        row.setOpaque(false);
        int[] picked = {-1};
        for (int i = 0; i < options.length; i++) {
            int index = i;
            JButton b = button(options[i]);
            b.addActionListener(e -> { picked[0] = index; d.dispose(); });
            row.add(b);
        }
        root.add(label(title, 24, GOLD, true), BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        root.add(row, BorderLayout.SOUTH);
        d.setContentPane(root);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.pack();
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
        return picked[0];
    }
}