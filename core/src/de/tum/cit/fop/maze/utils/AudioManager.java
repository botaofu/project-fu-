package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

/**
 * AudioManager - Manages background music and sound effects for the game.
 * Implements singleton pattern for global access.
 */
public class AudioManager {
    private static AudioManager instance;

    // Background music
    private Music gameMusic;
    private Music menuMusic;
    private Music currentMusic;
    
    // Level-specific BGM
    private Music[] levelMusic;
    private static final String[] LEVEL_MUSIC_FILES = {
        "music/Minute Waltz.wav",
        "music/La Campanella.wav",
        "music/It's gormin' time.mp3",
        "music/FantasieIm promptu.wav",
        "music/Moonlight Sonata.mp3"
    };

    // Sound effects
    private Sound lifeLostSound;
    private Sound keyCollectedSound;
    private Sound victorySound;
    private Sound gameOverSound;
    private Sound collectItemSound;
    private Sound attackSound;
    private static Sound enemyHitSound;
    private static Sound buttonClickSound;

    // Volume settings
    private float musicVolume = 0.5f;
    private static float sfxVolume = 0.7f;
    private boolean musicEnabled = true;
    private static boolean sfxEnabled = true;

    private AudioManager() {
        loadAudio();
    }

    /**
     * Get the singleton instance.
     */
    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    /**
     * Load all audio files.
     */    private void loadAudio() {
        try {
            // Load background music
            if (Gdx.files.internal("music/24 Caprices.wav").exists()) {
                gameMusic = Gdx.audio.newMusic(Gdx.files.internal("music/24 Caprices.wav"));
                gameMusic.setLooping(true);
                gameMusic.setVolume(musicVolume);
            }

            // Menu music (use same file or different if available)
            if (Gdx.files.internal("menu.mp3").exists()) {
                menuMusic = Gdx.audio.newMusic(Gdx.files.internal("menu.mp3"));
            } else if (gameMusic != null) {
                menuMusic = gameMusic; // Fallback to game music
            }
            if (menuMusic != null) {
                menuMusic.setLooping(true);
                menuMusic.setVolume(musicVolume * 1f);
            }
            
            // Load level-specific BGM
            levelMusic = new Music[LEVEL_MUSIC_FILES.length];
            for (int i = 0; i < LEVEL_MUSIC_FILES.length; i++) {
                if (Gdx.files.internal(LEVEL_MUSIC_FILES[i]).exists()) {
                    levelMusic[i] = Gdx.audio.newMusic(Gdx.files.internal(LEVEL_MUSIC_FILES[i]));
                    levelMusic[i].setLooping(true);
                    levelMusic[i].setVolume(musicVolume);
                    Gdx.app.log("AudioManager", "Loaded level music: " + LEVEL_MUSIC_FILES[i]);
                }
            }

            // Load sound effects (create simple beep sounds if files don't exist)
            loadSoundEffects();

            Gdx.app.log("AudioManager", "Audio loaded successfully");
        } catch (Exception e) {
            Gdx.app.error("AudioManager", "Error loading audio: " + e.getMessage());
        }
    }

    /**
     * Load sound effect files.
     */
    private void loadSoundEffects() {
        try {
            if (Gdx.files.internal("sounds/life_lost.mp3").exists()) {
                lifeLostSound = Gdx.audio.newSound(Gdx.files.internal("sounds/life_lost.mp3"));
            }
            if (Gdx.files.internal("sounds/key_collected.wav").exists()) {
                keyCollectedSound = Gdx.audio.newSound(Gdx.files.internal("sounds/key_collected.wav"));
            }
            if (Gdx.files.internal("sounds/victory.mp3").exists()) {
                victorySound = Gdx.audio.newSound(Gdx.files.internal("sounds/victory.mp3"));
            }
            if (Gdx.files.internal("sounds/game_over.wav").exists()) {
                gameOverSound = Gdx.audio.newSound(Gdx.files.internal("sounds/game_over.wav"));
            }
            if (Gdx.files.internal("sounds/collect.mp3").exists()) {
                collectItemSound = Gdx.audio.newSound(Gdx.files.internal("sounds/collect.mp3"));
            }
            if (Gdx.files.internal("sounds/attack.ogg").exists()) {
                attackSound = Gdx.audio.newSound(Gdx.files.internal("sounds/attack.ogg"));
            }
            if (Gdx.files.internal("sounds/enemy_hit.ogg").exists()) {
                enemyHitSound = Gdx.audio.newSound(Gdx.files.internal("sounds/enemy_hit.ogg"));
            }
            if (Gdx.files.internal("sounds/sounds_random_click.ogg").exists()) {
                buttonClickSound = Gdx.audio.newSound(Gdx.files.internal("sounds/sounds_random_click.ogg"));
            }

        } catch (Exception e) {
            Gdx.app.log("AudioManager", "Some sound effects not found: " + e.getMessage());
        }
    }

    /**
     * Play game background music.
     */
    public void playGameMusic() {
        if (!musicEnabled) return;
        stopCurrentMusic();
        if (gameMusic != null) {
            currentMusic = gameMusic;
            gameMusic.setVolume(musicVolume);
            gameMusic.play();
        }
    }

    /**
     * Play level-specific background music based on level number.
     */
    public void playLevelMusic(int levelNumber) {
        if (!musicEnabled) return;
        stopCurrentMusic();
        
        // Select music based on level (cycle through available tracks)
        int musicIndex = (levelNumber - 1) % LEVEL_MUSIC_FILES.length;
        if (levelMusic != null && musicIndex >= 0 && musicIndex < levelMusic.length && levelMusic[musicIndex] != null) {
            currentMusic = levelMusic[musicIndex];
            currentMusic.setVolume(musicVolume);
            currentMusic.play();
            Gdx.app.log("AudioManager", "Playing level " + levelNumber + " music: " + LEVEL_MUSIC_FILES[musicIndex]);
        } else if (gameMusic != null) {
            // Fallback to default game music
            currentMusic = gameMusic;
            gameMusic.setVolume(musicVolume);
            gameMusic.play();
        }
    }
    
    /**
     * Play menu background music.
     */
    public void playMenuMusic() {
        if (!musicEnabled) return;
        stopCurrentMusic();
        if (menuMusic != null) {
            currentMusic = menuMusic;
            menuMusic.setVolume(musicVolume * 0.7f);
            menuMusic.play();
        }
    }

    /**
     * Stop current music.
     */
    public void stopCurrentMusic() {
        if (currentMusic != null && currentMusic.isPlaying()) {
            currentMusic.stop();
        }
    }

    /**
     * Pause current music.
     */
    public void pauseMusic() {
        if (currentMusic != null && currentMusic.isPlaying()) {
            currentMusic.pause();
        }
    }

    /**
     * Resume current music.
     */
    public void resumeMusic() {
        if (musicEnabled && currentMusic != null && !currentMusic.isPlaying()) {
            currentMusic.play();
        }
    }

    // Sound effect methods
    public void playLifeLost() {
        playSound(lifeLostSound, 0.6f);
    }

    public void playKeyCollected() {
        playSound(keyCollectedSound);
    }

    public void playVictory() {
        playSound(victorySound);
    }

    public void playGameOver() {
        playSound(gameOverSound);
    }

    public void playCollectItem() {
        playSound(collectItemSound,2.5f);
    }

    public void playAttack() {
        playSound(attackSound);
    }

    public static void playEnemyHit() {
        playSound(enemyHitSound);
    }

    public static void playButtonClick() {
        playSound(buttonClickSound);
    }

    /**
     * Play a sound effect.
     */
    private static void playSound(Sound sound) {
        if (sfxEnabled && sound != null) {
            sound.play(sfxVolume);
        }
    }

    private static void playSound(Sound sound, float mut) {
        if (sfxEnabled && sound != null) {
            sound.play(sfxVolume*mut);
        }
    }

    // Volume control
    public void setMusicVolume(float volume) {
        this.musicVolume = Math.max(0, Math.min(1, volume));
        if (currentMusic != null) {
            currentMusic.setVolume(musicVolume);
        }
    }

    public void setSfxVolume(float volume) {
        this.sfxVolume = Math.max(0, Math.min(1, volume));
    }

    public float getMusicVolume() {
        return musicVolume;
    }

    public float getSfxVolume() {
        return sfxVolume;
    }

    public void setMusicEnabled(boolean enabled) {
        this.musicEnabled = enabled;
        if (!enabled) {
            stopCurrentMusic();
        }
    }

    public void setSfxEnabled(boolean enabled) {
        this.sfxEnabled = enabled;
    }

    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    public boolean isSfxEnabled() {
        return sfxEnabled;
    }

    /**
     * Dispose all audio resources.
     */
    public void dispose() {
        if (gameMusic != null) gameMusic.dispose();
        if (menuMusic != null && menuMusic != gameMusic) menuMusic.dispose();
        if (levelMusic != null) {
            for (Music m : levelMusic) {
                if (m != null) m.dispose();
            }
        }
        if (lifeLostSound != null) lifeLostSound.dispose();
        if (keyCollectedSound != null) keyCollectedSound.dispose();
        if (victorySound != null) victorySound.dispose();
        if (gameOverSound != null) gameOverSound.dispose();
        if (collectItemSound != null) collectItemSound.dispose();
        if (attackSound != null) attackSound.dispose();
        if (enemyHitSound != null) enemyHitSound.dispose();
        if (buttonClickSound != null) buttonClickSound.dispose();
    }
}
