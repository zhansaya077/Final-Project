package com.gladiator.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.gladiator.events.EventBus;
import com.gladiator.events.EventListener;
import com.gladiator.events.GameEvent;

/**
 * AudioManager (Singleton) — управляет фоновой музыкой и звуковыми эффектами.
 *
 * Паттерн Observer: подписывается на EventBus и реагирует на игровые события,
 * воспроизводя соответствующие звуки без прямой связи с GameScreen.
 *
 * Phase 4: добавлен как обязательный компонент для завершения архитектуры.
 * Все аудио-файлы опциональны — менеджер работает без них (graceful degradation).
 */
public class AudioManager {

    /** Режимы фоновой музыки — каждому соответствует отдельный трек. */
    public enum MusicMode {
        MENU,       // спокойная тема главного меню
        ARENA,      // боевая музыка во время волн
        BOSS,       // интенсивная тема финального босса
        GAME_OVER,  // тема поражения
        VICTORY     // тема победы
    }

    private static AudioManager instance;

    private Music currentMusic;
    private MusicMode currentMode;

    // Звуки, загружаемые при наличии файлов
    private Sound hitSound;
    private Sound deathSound;
    private Sound upgradeSound;
    private Sound bossRoarSound;

    // EventBus listeners — храним ссылки для последующей отписки
    private final EventListener onEnemyHurt;
    private final EventListener onPlayerHurt;
    private final EventListener onEnemyDied;
    private final EventListener onUpgradeSelected;
    private boolean listenersAttached;

    private static final float MUSIC_VOLUME  = 0.55f;
    private static final float SOUND_VOLUME  = 0.75f;

    private AudioManager() {
        // Загружаем звуки если файлы существуют
        hitSound      = tryLoadSound("audio/sounds/hit.wav");
        deathSound    = tryLoadSound("audio/sounds/death.wav");
        upgradeSound  = tryLoadSound("audio/sounds/upgrade.wav");
        bossRoarSound = tryLoadSound("audio/sounds/boss_roar.wav");

        onEnemyHurt       = e -> playHit();
        onPlayerHurt      = e -> playHit();
        onEnemyDied       = e -> playDeath();
        onUpgradeSelected = e -> playUpgrade();

        listenersAttached = false;
    }

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    // ─────────────────────────────────────────────
    //  Observer: подписка на EventBus
    // ─────────────────────────────────────────────

    /**
     * Подписывает AudioManager на игровые события.
     * Вызывается один раз в GladiatorGame.create().
     */
    public void attachToEvents() {
        if (listenersAttached) return;
        EventBus bus = EventBus.getInstance();
        bus.subscribe(GameEvent.Type.ENEMY_HURT,       onEnemyHurt);
        bus.subscribe(GameEvent.Type.PLAYER_HURT,      onPlayerHurt);
        bus.subscribe(GameEvent.Type.ENEMY_DIED,       onEnemyDied);
        bus.subscribe(GameEvent.Type.UPGRADE_SELECTED, onUpgradeSelected);
        listenersAttached = true;
    }

    /**
     * Отписывает AudioManager от EventBus (при завершении игры).
     */
    public void detachFromEvents() {
        if (!listenersAttached) return;
        EventBus bus = EventBus.getInstance();
        bus.unsubscribe(GameEvent.Type.ENEMY_HURT,       onEnemyHurt);
        bus.unsubscribe(GameEvent.Type.PLAYER_HURT,      onPlayerHurt);
        bus.unsubscribe(GameEvent.Type.ENEMY_DIED,       onEnemyDied);
        bus.unsubscribe(GameEvent.Type.UPGRADE_SELECTED, onUpgradeSelected);
        listenersAttached = false;
    }

    // ─────────────────────────────────────────────
    //  Музыка
    // ─────────────────────────────────────────────

    /**
     * Запускает фоновую музыку для указанного режима.
     * Если трек уже играет в этом режиме — ничего не делает.
     */
    public void playMusic(MusicMode mode) {
        if (mode == currentMode && currentMusic != null && currentMusic.isPlaying()) return;
        stopMusic();

        String path = getMusicPath(mode);
        Music music = tryLoadMusic(path);
        if (music == null) return;

        currentMusic = music;
        currentMode  = mode;
        currentMusic.setLooping(true);
        currentMusic.setVolume(MUSIC_VOLUME);
        currentMusic.play();
    }

    public void stopMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic.dispose();
            currentMusic = null;
        }
        currentMode = null;
    }

    public void pauseMusic() {
        if (currentMusic != null && currentMusic.isPlaying()) {
            currentMusic.pause();
        }
    }

    public void resumeMusic() {
        if (currentMusic != null && !currentMusic.isPlaying()) {
            currentMusic.play();
        }
    }

    // ─────────────────────────────────────────────
    //  Звуковые эффекты
    // ─────────────────────────────────────────────

    public void playHit() {
        if (hitSound != null) {
            hitSound.play(SOUND_VOLUME);
        }
    }

    public void playDeath() {
        if (deathSound != null) {
            deathSound.play(SOUND_VOLUME);
        }
    }

    public void playUpgrade() {
        if (upgradeSound != null) {
            upgradeSound.play(SOUND_VOLUME);
        }
    }

    public void playBossRoar() {
        if (bossRoarSound != null) {
            bossRoarSound.play(SOUND_VOLUME);
        }
    }

    // ─────────────────────────────────────────────
    //  Dispose
    // ─────────────────────────────────────────────

    public void dispose() {
        detachFromEvents();
        stopMusic();
        disposeSound(hitSound);
        disposeSound(deathSound);
        disposeSound(upgradeSound);
        disposeSound(bossRoarSound);
        hitSound = deathSound = upgradeSound = bossRoarSound = null;
    }

    // ─────────────────────────────────────────────
    //  Вспомогательные методы
    // ─────────────────────────────────────────────

    private String getMusicPath(MusicMode mode) {
        switch (mode) {
            case MENU:      return "audio/music/menu.ogg";
            case BOSS:      return "audio/music/boss.ogg";
            case GAME_OVER: return "audio/music/gameover.ogg";
            case VICTORY:   return "audio/music/victory.ogg";
            case ARENA:     // fall-through
            default:        return "audio/music/arena.ogg";
        }
    }

    /** Загружает Music, возвращает null если файл не найден. */
    private Music tryLoadMusic(String path) {
        try {
            if (Gdx.files.internal(path).exists()) {
                return Gdx.audio.newMusic(Gdx.files.internal(path));
            }
        } catch (Exception e) {
            Gdx.app.log("AudioManager", "Cannot load music: " + path);
        }
        return null;
    }

    /** Загружает Sound, возвращает null если файл не найден. */
    private Sound tryLoadSound(String path) {
        try {
            if (Gdx.files.internal(path).exists()) {
                return Gdx.audio.newSound(Gdx.files.internal(path));
            }
        } catch (Exception e) {
            Gdx.app.log("AudioManager", "Cannot load sound: " + path);
        }
        return null;
    }

    private void disposeSound(Sound sound) {
        if (sound != null) {
            sound.dispose();
        }
    }
}
