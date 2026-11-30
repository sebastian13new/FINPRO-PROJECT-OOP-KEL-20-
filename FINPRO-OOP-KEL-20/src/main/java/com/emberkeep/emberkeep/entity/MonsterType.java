package com.emberkeep.emberkeep.entity;

public enum MonsterType {
    PATROL(100),
    CHASER(150),
    RANGED(200);

    private final int score;

    MonsterType(int score) { this.score = score; }

    public int getScore() { return score; }
}
