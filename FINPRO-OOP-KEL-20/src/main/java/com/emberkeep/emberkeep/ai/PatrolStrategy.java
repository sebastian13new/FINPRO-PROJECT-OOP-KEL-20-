package com.emberkeep.emberkeep.ai;

import com.emberkeep.emberkeep.entity.Monster;
import com.emberkeep.emberkeep.level.World;

/** Bolak-balik kiri-kanan. Berbalik saat menabrak dinding atau di tepi lubang. */
public class PatrolStrategy implements MonsterStrategy {
    @Override
    public void update(Monster monster, World world, double dt) {
        boolean moved = monster.moveBy(monster.getDirX() * monster.getSpeed() * dt, 0, world);
        if (!moved) {
            monster.setDirX(-monster.getDirX());
        }
    }
}
