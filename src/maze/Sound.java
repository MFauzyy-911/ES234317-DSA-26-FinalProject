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