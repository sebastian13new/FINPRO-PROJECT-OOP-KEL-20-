package com.emberkeep.emberkeep.boss;

import com.emberkeep.emberkeep.core.GameManager;
import com.emberkeep.emberkeep.entity.Entity;
import com.emberkeep.emberkeep.entity.Player;
import com.emberkeep.emberkeep.level.World;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Bola bayangan fase 3. Kalau mengenai cermin yang menghadap ATAS, bola berbalik ke boss. */
public class ShadowOrb extends Entity {
    private double vx;
    private double vy;
    private boolean reflected;
    private final int damage;

    public ShadowOrb(double centerX, double centerY, double vx, double vy, int damage) {
        super(centerX - 9, centerY - 9, 18, 18);
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
    }

    @Override
    public void update(World world, double dt) {
        x += vx * dt;
        y += vy * dt;
        if (world.collidesWithWall(getBounds())) {
            destroy();
            return;
        }

        if (!reflected) {
            for (Mirror mirror : world.getAll(Mirror.class)) {
                if (intersects(mirror)) {
                    if (mirror.facesUp()) {
                        reflected = true;
                        GameManager.getInstance().showMessage("Sinar terpantul ke Penjaga!");
                    } else {
                        destroy();
                    }
                    return;
                }
            }
            Player player = world.getFirst(Player.class);
            if (player != null && intersects(player)) {
                player.takeDamage(1);
                destroy();
            }
        } else {
            Boss boss = world.getFirst(Boss.class);
            if (boss == null) {
                destroy();
                return;
            }
            double dx = boss.getCenterX() - getCenterX();
            double dy = boss.getCenterY() - getCenterY();
            double length = Math.max(1, Math.hypot(dx, dy));
            vx = dx / length * 280;
            vy = dy / length * 280;
            if (intersects(boss)) {
                boss.applyDamage(damage, world);
                destroy();
            }
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(reflected ? Color.web("#f2b544") : Color.web("#1a0b2e"));
        gc.fillOval(x, y, width, height);
        gc.setStroke(reflected ? Color.web("#fff3c4") : Color.web("#b366ff"));
        gc.strokeOval(x, y, width, height);
    }
}
