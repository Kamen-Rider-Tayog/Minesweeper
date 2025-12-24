package com.mycompany.minesweeper;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;

public class SoundManager {
    private Clip clickSound;
    private Clip flagSound;
    private Clip winSound;
    private Clip loseSound;
    
    public SoundManager() {
        loadSounds();
    }
    
    private void loadSounds() {
        try {
            System.out.println("Loading sounds...");
            
            // Load .wav files (not .mp3)
            clickSound = loadSound("/assets/click.wav");
            flagSound = loadSound("/assets/flag.wav");
            winSound = loadSound("/assets/win.wav");
            loseSound = loadSound("/assets/lose.wav");
            
            System.out.println("Sound loading complete.");
            
        } catch (Exception e) {
            System.err.println("Error in SoundManager: " + e.getMessage());
            // Continue without sounds
        }
    }
    
    private Clip loadSound(String resourcePath) {
        try {
            URL soundURL = getClass().getResource(resourcePath);
            if (soundURL == null) {
                System.err.println("Resource not found: " + resourcePath);
                return null;
            }
            
            System.out.println("Loading sound from: " + soundURL);
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(soundURL);
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            System.out.println("Successfully loaded: " + resourcePath);
            return clip;
            
        } catch (Exception e) {
            System.err.println("Failed to load sound " + resourcePath + ": " + e.getMessage());
            return null;
        }
    }
    
    public void playSound(Clip sound) {
        if (sound != null) {
            try {
                // Reset to beginning if already playing
                if (sound.isRunning()) {
                    sound.stop();
                }
                sound.setFramePosition(0);
                sound.start();
            } catch (Exception e) {
                System.err.println("Error playing sound: " + e.getMessage());
            }
        }
    }
    
    public Clip getClickSound() {
        return clickSound;
    }
    
    public Clip getFlagSound() {
        return flagSound;
    }
    
    public Clip getWinSound() {
        return winSound;
    }
    
    public Clip getLoseSound() {
        return loseSound;
    }
}