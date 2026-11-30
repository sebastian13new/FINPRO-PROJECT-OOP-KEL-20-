package com.emberkeep.emberkeep.ai;

import com.emberkeep.emberkeep.entity.Monster;
import com.emberkeep.emberkeep.level.World;

/** Cara sebuah monster bergerak dan menyerang. */
public interface MonsterStrategy {
    void update(Monster monster, World world, double dt);
}
