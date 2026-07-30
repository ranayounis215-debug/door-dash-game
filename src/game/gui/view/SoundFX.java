package game.gui.view;

import javafx.scene.media.AudioClip;

import java.util.HashMap;
import java.util.Map;


public final class SoundFX {

    private static final Map<String, AudioClip> CACHE = new HashMap<String, AudioClip>();

    public static final String CLICK    = "click.wav";
    public static final String SELECT   = "select.wav";
    public static final String START    = "start.wav";
    public static final String MAGIC    = "magic.wav";
    public static final String DOOR     = "door-creak.wav";
    public static final String DOOR_END = "door-slam.mp3";
    public static final String VICTORY  = "victory-pop.mp3";

    private SoundFX() { }

    public static void play(String filename) {
        play(filename, 0.7);
    }

    public static void play(String filename, double volume) {
        if (filename == null) return;
        AudioClip clip = CACHE.get(filename);
        if (clip == null && !CACHE.containsKey(filename)) {
            try {
                java.net.URL url = SoundFX.class.getResource("/sounds/" + filename);
                if (url != null) clip = new AudioClip(url.toExternalForm());
            } catch (Exception ignored) {}
            CACHE.put(filename, clip);
        }
        if (clip != null) {
            try { clip.setVolume(Math.max(0.0, Math.min(1.0, volume))); clip.play(); }
            catch (Exception ignored) {}
        }
    }
}
