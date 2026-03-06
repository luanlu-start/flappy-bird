package flappybirds;

import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 * Singleton class for managing all game audio clips.
 * Provides methods to play various sound effects used in the game.
 * 
 * Usage: AudioManager.getInstance().playClick();
 * 
 * Sound files must be located in the Assets folder.
 * 
 * @author Group 6 - SE1907
 */
public class AudioManager {

    private static AudioManager instance;

    /**
     * Returns the singleton instance of AudioManager.
     * @return AudioManager instance
     */
    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    // Declare all audio Clips
    private Clip click, fly, g1, g2, g3, hit, ok, score, thankyou;

    /**
     * Private constructor to load all sound files.
     */
    private AudioManager() {
        // Load all sound files
        click = loadSound("Assets/click.wav");
        fly = loadSound("Assets/fly.wav");
        g1 = loadSound("Assets/g1.wav");
        g2 = loadSound("Assets/g2.wav");
        g3 = loadSound("Assets/g3.wav");
        hit = loadSound("Assets/hit.wav");
        ok = loadSound("Assets/ok.wav");
        score = loadSound("Assets/score.wav");
        thankyou = loadSound("Assets/thankyou.wav");
    }

    /**
     * Loads a sound file and returns a Clip object.
     * @param filePath Path to the sound file
     * @return Clip object or null if loading fails
     */
    private Clip loadSound(String filePath) {
        try {
            File soundFile = new File(filePath);
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            return clip;
        } catch (Exception e) {
            System.err.println("Error loading sound file: " + filePath);
            return null;
        }
    }

    /**
     * Plays the given Clip from the beginning.
     * @param clip Clip to play
     */
    private void playSound(Clip clip) {
        if (clip != null) {
            clip.setFramePosition(0); // Rewind to the beginning
            clip.start();
        }
    }
    
    /** Plays the click sound effect. */
    public void playClick() { playSound(click); }
    /** Plays the fly sound effect. */
    public void playFly() { playSound(fly); }
    /** Plays the g1 sound effect. */
    public void playG1() { playSound(g1); }
    /** Plays the g2 sound effect. */
    public void playG2() { playSound(g2); }
    /** Plays the g3 sound effect. */
    public void playG3() { playSound(g3); }
    /** Plays the hit sound effect. */
    public void playHit() { playSound(hit); }
    /** Plays the OK sound effect. */
    public void playOK() { playSound(ok); }
    /** Plays the score sound effect. */
    public void playScore() { playSound(score); }
    /** Plays the thank you sound effect. */
    public void playThankYou() { playSound(thankyou); }
}