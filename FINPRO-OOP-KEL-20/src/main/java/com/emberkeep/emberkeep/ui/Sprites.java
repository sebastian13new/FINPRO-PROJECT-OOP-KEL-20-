package com.emberkeep.emberkeep.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.net.URL;

/**
 * Memuat dan menggambar sprite karakter dari folder resources/sprites.
 * Kalau file gambar tidak ada, method draw...() mengembalikan false,
 * sehingga class pemanggil bisa kembali menggambar bentuk sederhana.
 */
public final class Sprites {
    public static final int DOWN = 0;
    public static final int LEFT = 1;
    public static final int RIGHT = 2;
    public static final int UP = 3;

    private static Image julia;
    private static Image monsters;
    private static Image boss;
    private static Image sword;

    private Sprites() { }

    private static Image load(String fileName) {
        URL url = Sprites.class.getResource("/sprites/" + fileName);
        if (url == null) {
            System.out.println("[Sprites] File tidak ditemukan: " + fileName);
            return null;
        }
        return new Image(url.toExternalForm());
    }

    /** Julia: direction 0-3 (DOWN, LEFT, RIGHT, UP), frame 0 = diam, 1-2 = berjalan. */
    public static boolean drawJulia(GraphicsContext gc, int direction, int frame,
                                    double centerX, double bottomY) {
        if (julia == null) julia = load("julia.png");
        if (julia == null) return false;
        gc.drawImage(julia, frame * 32, direction * 32, 32, 32, centerX - 16, bottomY - 32, 32, 32);
        return true;
    }

    /** Monster: row 0 = slime (patroli), 1 = kelelawar (pengejar), 2 = hantu (penembak). */
    public static boolean drawMonster(GraphicsContext gc, int row, int frame, double centerX, double centerY) {
        if (monsters == null) monsters = load("monsters.png");
        if (monsters == null) return false;
        gc.drawImage(monsters, frame * 32, row * 32, 32, 32, centerX - 16, centerY - 16, 32, 32);
        return true;
    }

    /** Boss Penjaga Bayangan: 2 frame berukuran 64 x 64. */
    public static boolean drawBoss(GraphicsContext gc, int frame, double centerX, double centerY) {
        if (boss == null) boss = load("boss.png");
        if (boss == null) return false;
        gc.drawImage(boss, frame * 64, 0, 64, 64, centerX - 32, centerY - 32, 64, 64);
        return true;
    }

    /**
     * Pedang Julia. ember = true memakai Pedang Bara (oranye menyala).
     * angleDegrees: 0 = mata pedang menghadap ATAS, 90 = KANAN, 180 = BAWAH, 270 = KIRI.
     * (handleX, handleY) = titik gagang yang digenggam Julia.
     */
    public static boolean drawSword(GraphicsContext gc, boolean ember, double handleX, double handleY,
                                    double angleDegrees) {
        if (sword == null) sword = load("sword.png");
        if (sword == null) return false;
        gc.save();
        gc.translate(handleX, handleY);
        gc.rotate(angleDegrees);
        // gagang ada di titik (16, 26) pada gambar 32 x 32
        gc.drawImage(sword, ember ? 32 : 0, 0, 32, 32, -16, -26, 32, 32);
        gc.restore();
        return true;
    }
}
