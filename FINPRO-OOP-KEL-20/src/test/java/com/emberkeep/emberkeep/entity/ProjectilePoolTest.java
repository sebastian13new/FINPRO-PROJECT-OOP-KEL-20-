package com.emberkeep.emberkeep.entity;

import com.emberkeep.emberkeep.level.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ProjectilePoolTest {

    @Test
    void peluruBekasDipakaiUlang() {
        World world = new World();
        ProjectilePool pool = new ProjectilePool();

        Projectile pertama = pool.acquire(world);
        pool.release(pertama);
        Projectile kedua = pool.acquire(world);

        assertSame(pertama, kedua);
        assertEquals(1, pool.getCreatedCount());
    }

    @Test
    void poolKosongMembuatPeluruBaru() {
        World world = new World();
        ProjectilePool pool = new ProjectilePool();

        pool.acquire(world);
        pool.acquire(world);

        assertEquals(2, pool.getCreatedCount());
    }
}
