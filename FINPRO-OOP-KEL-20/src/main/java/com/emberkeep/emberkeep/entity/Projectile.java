package com.emberkeep.emberkeep.entity;

import com.emberkeep.emberkeep.level.World;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Peluru sihir musuh. Tidak pernah dihapus, hanya dinonaktifkan lalu dipakai ulang. */
public class Projectile extends Entity {
    private final ProjectilePool pool;
    private double vx;
    private double vy;
    private boolean active;

    Projectile(ProjectilePool pool) {
        super(0, 0, 10, 10);
        this.pool = pool;
    }

    public void fire(double centerX, double centerY, double vx, double vy) {
        setPosition(centerX - width / 2, centerY - height / 2);
        this.vx = vx;
        this.vy = vy;
        active = true;
    }

    @Override
    public void update(World world, double dt) {
        if (!active) return;
        x += vx * dt;
        y += vy * dt;
        if (world.collidesWithWall(getBounds())) {
            deactivate();
            return;
        }
        Player player = world.getFirst(Player.class);
        if (player != null && intersects(player)) {
            player.takeDamage(1);
            deactivate();
        }
    }

    private void deactivate() {
        active = false;
        pool.release(this);
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active) return;
        gc.setFill(Color.web("#b366ff"));
        gc.fillOval(x, y, width, height);
        gc.setFill(Color.web("#efd9ff"));
        gc.fillOval(x + 3, y + 3, 4, 4);
    }

    public boolean isActive() { return active; }
}
