package com.emberkeep.emberkeep.entity;

import com.emberkeep.emberkeep.level.World;

import java.util.ArrayDeque;
import java.util.Deque;

public class ProjectilePool {
    private final Deque<Projectile> free = new ArrayDeque<>();
    private int createdCount;

    /** Ambil peluru bekas kalau ada; kalau habis, baru buat yang baru. */
    public Projectile acquire(World world) {
        Projectile projectile = free.poll();
        if (projectile == null) {
            projectile = new Projectile(this);
            createdCount++;
            world.spawn(projectile);
        }
        return projectile;
    }

    /** Kembalikan peluru ke pool supaya bisa dipakai lagi. */
    void release(Projectile projectile) {
        free.push(projectile);
    }

    public int getCreatedCount() { return createdCount; }
    public int getFreeCount() { return free.size(); }
}
