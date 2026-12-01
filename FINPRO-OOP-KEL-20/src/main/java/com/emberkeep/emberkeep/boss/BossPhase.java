package com.emberkeep.emberkeep.boss;

import com.emberkeep.emberkeep.level.World;
import javafx.scene.canvas.GraphicsContext;

/** Satu fase pertarungan boss. */
public interface BossPhase {
    void enter(Boss boss, World world);
    void update(Boss boss, World world, double dt);

    default void onDamaged(Boss boss, World world) { }
    default void render(Boss boss, GraphicsContext gc) { }
}
