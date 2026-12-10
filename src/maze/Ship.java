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
import javax.swing.*;

/** Pilihan tampilan pesawat: bentuk (0 roket, 1 jet, 2 UFO) dan warna. */
record Ship(int shape, Color color) {
    private static final String[] SHAPES = {"Roket", "Jet delta", "UFO"};
    private static final String[] NAMES = {"Biru", "Merah", "Hijau", "Kuning", "Ungu"};
    private static final Color[] COLORS = {new Color(80, 130, 245), new Color(235, 75, 85),
            new Color(50, 200, 120), new Color(245, 190, 40), new Color(165, 100, 240)};

    /** Dialog pilih pesawat dengan pratinjau. Mengembalikan null bila dibatalkan. */
    static Ship choose(Component parent, String title, int defaultColor) {
        int[] pick = {0, defaultColor};
        JComponent preview = new JComponent() {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                MazeApp.SpaceBoard.drawShip(g, getWidth() / 2.0, getHeight() / 2.0, 55, 0, 0,
                        new Ship(pick[0], COLORS[pick[1]]));
                g.dispose();
            }
        };
        preview.setPreferredSize(new Dimension(260, 150));
        JButton shape = Theme.button("Bentuk: " + SHAPES[0]);
        JButton color = Theme.button("Warna: " + NAMES[defaultColor]);
        shape.addActionListener(e -> {
            pick[0] = (pick[0] + 1) % SHAPES.length;
            shape.setText("Bentuk: " + SHAPES[pick[0]]);
            preview.repaint();
        });
        color.addActionListener(e -> {
            pick[1] = (pick[1] + 1) % COLORS.length;
            color.setText("Warna: " + NAMES[pick[1]]);
            preview.repaint();
        });
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 8));
        buttons.setOpaque(false);
        buttons.add(shape);
        buttons.add(color);
        p.add(preview, BorderLayout.CENTER);
        p.add(buttons, BorderLayout.SOUTH);
        return Theme.dialog(parent, title, p, "Pilih", "Batal") == 0
                ? new Ship(pick[0], COLORS[pick[1]]) : null;
    }
}