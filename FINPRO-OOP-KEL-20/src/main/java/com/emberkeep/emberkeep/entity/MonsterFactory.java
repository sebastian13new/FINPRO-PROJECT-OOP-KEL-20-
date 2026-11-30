package com.emberkeep.emberkeep.entity;

import com.emberkeep.emberkeep.ai.ChaseStrategy;
import com.emberkeep.emberkeep.ai.PatrolStrategy;
import com.emberkeep.emberkeep.ai.RangedStrategy;
import javafx.scene.paint.Color;

public final class MonsterFactory {
    private MonsterFactory() { }

    public static Monster create(MonsterType type, double x, double y) {
        return switch (type) {
            case PATROL -> new Monster(x, y, type, 3, 60, Color.web("#5cc8c2"), new PatrolStrategy());
            case CHASER -> new Monster(x, y, type, 4, 85, Color.web("#e8455a"), new ChaseStrategy(220));
            case RANGED -> new Monster(x, y, type, 3, 50, Color.web("#b366ff"), new RangedStrategy());
        };
    }
}
