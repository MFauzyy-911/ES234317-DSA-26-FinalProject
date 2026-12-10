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

import java.io.File;
import javax.sound.sampled.*;

/** Sound effect: semua suara dari file WAV di folder Sound/. */
public final class Sound {
    private Sound() {}

    public static void step() { play("Sound/mixkit-sci-fi-positive-notification-266.wav"); }
    public static void bump() { play("Sound/mixkit-electronic-retro-block-hit-2185.wav"); }
    public static void win()  { play("Sound/mixkit-casino-bling-achievement-2067.wav");}
    public static void hint() { play("Sound/shooting-star-hint.wav"); }
    

    private static Clip ambient;
    private static final javax.swing.Timer idleTimer = new javax.swing.Timer(4000, e -> idle());

    /** Dipanggil saat pemain beraksi: musik berhenti, lanjut lagi setelah 4 detik diam. */
    public static void activity() {
        if (ambient != null) ambient.stop();
        idleTimer.setRepeats(false);
        idleTimer.restart();
    }

    /** Musik latar luar angkasa (disintesis, loop mulus 8 detik). */
    public static void idle() {
        try {
            if (ambient == null) {
                int rate = 22050, n = rate * 8;
                byte[] data = new byte[n * 2];
                double[] drone = {55, 82.5, 110, 165};        // semua kelipatan 1/8 Hz
                double[] chime = {440, 659.25, 554.375, 880};
                for (int i = 0; i < n; i++) {
                    double t = i / (double) rate, v = 0;
                    for (int k = 0; k < 4; k++) {
                        v += Math.sin(2 * Math.PI * drone[k] * t) * (0.6 + 0.4 * Math.sin(2 * Math.PI * (k + 1) * t / 8));
                    }
                    double u = t % 2;
                    v = v * 0.05 + 0.08 * Math.min(1, u * 50) * Math.exp(-3 * u)
                            * Math.sin(2 * Math.PI * chime[(int) t / 2] * u);
                    short s = (short) (v * 20000);
                    data[2 * i] = (byte) s;
                    data[2 * i + 1] = (byte) (s >> 8);
                }
                Clip c = AudioSystem.getClip();
                c.open(new AudioFormat(rate, 16, 1, true, false), data, 0, data.length);
                ambient = c;
            }
            if (!ambient.isRunning()) ambient.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            System.err.println("Musik idle tidak tersedia: " + e.getMessage());
        }
    }

    /** Putar file WAV. Kalau file tidak ada atau gagal, game tetap jalan tanpa suara. */
    private static void play(String path) {
        try {
            File file = new File(path);
            if (!file.exists()) {
                System.err.println("Sound file tidak ditemukan: " + file.getAbsolutePath());
                return;
            }
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(file));
            clip.addLineListener(e -> {
                if (e.getType() == LineEvent.Type.STOP) clip.close();
            });
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}