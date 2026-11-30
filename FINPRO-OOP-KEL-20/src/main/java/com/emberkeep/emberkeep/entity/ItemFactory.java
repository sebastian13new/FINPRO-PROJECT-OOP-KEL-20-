package com.emberkeep.emberkeep.entity;

import java.util.Random;

public final class ItemFactory {
    private static final Random RANDOM = new Random();

    private ItemFactory() { }

    public static Item create(ItemType type, double x, double y) {
        return new Item(x, y, type);
    }

    /** 40% Power, 15% Heart, 45% tidak ada drop. */
    public static Item randomDrop(double x, double y) {
        int roll = RANDOM.nextInt(100);
        if (roll < 40) return create(ItemType.POWER, x, y);
        if (roll < 55) return create(ItemType.HEART, x, y);
        return null;
    }
}
