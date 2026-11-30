package com.emberkeep.emberkeep.ai;

import com.emberkeep.emberkeep.entity.Monster;
import com.emberkeep.emberkeep.entity.Player;
import com.emberkeep.emberkeep.entity.ProjectilePool;
import com.emberkeep.emberkeep.level.World;

/** Menjaga jarak dari Julia dan menembakkan peluru sihir secara berkala. */
public class RangedStrategy implements MonsterStrategy {
    private static final double RANGE = 320;
    private static final double KEEP_AWAY = 130;
    private static final double FIRE_DELAY = 1.8;
    private static final double BULLET_SPEED = 170;

    @Override
    public void update(Monster monster, World world, double dt) {
        Player player = world.getFirst(Player.class);
        if (player == null) return;
        double dx = player.getCenterX() - monster.getCenterX();
        double dy = player.getCenterY() - monster.getCenterY();
        double distance = Math.hypot(dx, dy);
        if (distance > RANGE || distance < 1) return;

        if (distance < KEEP_AWAY) {                       // mundur menjauh
            double step = monster.getSpeed() * dt;
            monster.moveBy(-dx / distance * step, 0, world);
            monster.moveBy(0, -dy / distance * step, world);
        }

        if (monster.getCooldown() <= 0) {
            ProjectilePool pool = world.getService(ProjectilePool.class);
            if (pool != null) {
                pool.acquire(world).fire(monster.getCenterX(), monster.getCenterY(),
                        dx / distance * BULLET_SPEED, dy / distance * BULLET_SPEED);
            }
            monster.setCooldown(FIRE_DELAY);
        }
    }
}
