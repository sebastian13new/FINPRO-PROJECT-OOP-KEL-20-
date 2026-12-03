package com.emberkeep.emberkeep.level;

/** Objek yang memancarkan cahaya di ruangan gelap (misalnya Julia atau obor yang menyala). */
public interface LightSource {
    /** Jari-jari cahaya dalam piksel. 0 = tidak bercahaya. */
    double getLightRadius();
}
