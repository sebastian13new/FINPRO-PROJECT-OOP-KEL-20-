package com.emberkeep.emberkeep.core;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Pengatur semua suara di game (Singleton).
 * - SFX (efek pendek) pakai AudioClip, disimpan di cache supaya dimuat sekali saja.
 * - BGM (lagu latar) pakai MediaPlayer. Lagu ruangan diulang, lagu ending diputar sekali.
 */
public final class SoundManager {
    private static SoundManager instance;

    private final Map<String, AudioClip> sfxCache = new HashMap<>();
    private MediaPlayer bgmPlayer;
    private BgmTrack currentTrack;

    private double sfxVolume = 0.6;
    private double bgmVolume = 0.4;
    private boolean muted = false;

    private SoundManager() { }

    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    /** Cari file di folder resources/audio. Hasilnya null kalau tidak ada. */
    private URL findAudio(String fileName) {
        return SoundManager.class.getResource("/audio/" + fileName);
    }

    // ===== SFX =====
    public void playSfx(String fileName) {
        if (muted) return;

        AudioClip clip = sfxCache.get(fileName);
        if (clip == null) {
            URL url = findAudio(fileName);
            if (url == null) {
                System.out.println("[SoundManager] File SFX tidak ditemukan: " + fileName);
                return;
            }
            clip = new AudioClip(url.toExternalForm());
            sfxCache.put(fileName, clip);
        }
        clip.play(sfxVolume);
    }

    // ===== BGM =====
    public void playBgm(BgmTrack track) {
        if (track == null || track == currentTrack) {
            return; // lagu yang sama tidak diulang dari awal
        }
        stopBgm();

        URL url = findAudio(track.getFileName());
        if (url == null) {
            System.out.println("[SoundManager] File BGM tidak ditemukan: " + track.getFileName());
            return;
        }
        try {
            bgmPlayer = new MediaPlayer(new Media(url.toExternalForm()));
            // Kalau file tidak bisa diputar, tampilkan alasannya di console (bukan diam saja)
            bgmPlayer.setOnError(() -> System.out.println(
                    "[SoundManager] Gagal memutar " + track.getFileName() + ": " + bgmPlayer.getError()));
            bgmPlayer.setCycleCount(track.isLoop() ? MediaPlayer.INDEFINITE : 1);
            bgmPlayer.setVolume(muted ? 0 : bgmVolume);
            bgmPlayer.play();
            currentTrack = track;
            System.out.println("[SoundManager] Memutar BGM: " + track.getFileName());
        } catch (RuntimeException e) {
            System.out.println("[SoundManager] Gagal memutar " + track.getFileName() + ": " + e.getMessage());
        }
    }

    public void stopBgm() {
        if (bgmPlayer != null) {
            bgmPlayer.stop();
            bgmPlayer.dispose();
            bgmPlayer = null;
        }
        currentTrack = null;
    }

    // ===== Pengaturan =====
    public void toggleMute() {
        muted = !muted;
        if (bgmPlayer != null) {
            bgmPlayer.setVolume(muted ? 0 : bgmVolume);
        }
    }

    public boolean isMuted() { return muted; }

    public void setSfxVolume(double volume) {
        sfxVolume = Math.max(0, Math.min(1, volume));
    }

    public void setBgmVolume(double volume) {
        bgmVolume = Math.max(0, Math.min(1, volume));
        if (bgmPlayer != null && !muted) {
            bgmPlayer.setVolume(bgmVolume);
        }
    }

    public BgmTrack getCurrentTrack() { return currentTrack; }
}
