package com.emberkeep.emberkeep.ai;

import com.emberkeep.emberkeep.entity.Monster;
import com.emberkeep.emberkeep.entity.Player;
import com.emberkeep.emberkeep.level.World;

/** Mengejar Julia kalau jaraknya cukup dekat. */
public class ChaseStrategy implements MonsterStrategy {
    private final double range;

    public ChaseStrategy(double range) {
        this.range = range;
    }

    @Override
    public void update(Monster monster, World world, double dt) {
        Player player = world.getFirst(Player.class);
        if (player == null) return;
        double dx = player.getCenterX() - monster.getCenterX();
        double dy = player.getCenterY() - monster.getCenterY();
        double distance = Math.hypot(dx, dy);
        if (distance > range || distance < 1) return;

        double step = monster.getSpeed() * dt;
        monster.moveBy(dx / distance * step, 0, world);
        monster.moveBy(0, dy / distance * step, world);
    }
}
