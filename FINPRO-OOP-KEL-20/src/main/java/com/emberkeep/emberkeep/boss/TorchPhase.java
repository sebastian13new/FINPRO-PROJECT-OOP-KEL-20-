package com.emberkeep.emberkeep.boss;

import com.emberkeep.emberkeep.core.GameManager;
import com.emberkeep.emberkeep.entity.Player;
import com.emberkeep.emberkeep.entity.ProjectilePool;
import com.emberkeep.emberkeep.level.World;

import java.util.List;

/** Fase 1: perisai pecah kalau keempat obor menyala. */
public class TorchPhase implements BossPhase {
    private static final int NEXT_PHASE_HP = 20;
    private double ringTimer = 1.5;
    private double openTimer;

    @Override
    public void enter(Boss boss, World world) {
        boss.setVulnerable(false);
        boss.returnHome();
        for (Torch torch : world.getAll(Torch.class)) torch.extinguish();
        GameManager.getInstance().showMessage("FASE 1: Nyalakan keempat obor (E) untuk mematahkan perisai!");
    }

    @Override
    public void update(Boss boss, World world, double dt) {
        ringTimer -= dt;
        if (ringTimer <= 0) {
            fireRing(boss, world);
            ringTimer = 2.4;
        }

        List<Torch> torches = world.getAll(Torch.class);
        boolean allLit = !torches.isEmpty() && torches.stream().allMatch(Torch::isLit);

        if (!boss.isVulnerable() && allLit) {
            boss.setVulnerable(true);
            openTimer = 7;
            Player player = world.getFirst(Player.class);
            if (player != null) player.setEmberSword(true);
            GameManager.getInstance().showMessage("Perisai pecah! Pedang Bara menyala, serang sekarang!");
        }
        if (boss.isVulnerable()) {
            openTimer -= dt;
            if (openTimer <= 0) {
                boss.setVulnerable(false);
                torches.forEach(Torch::extinguish);
                GameManager.getInstance().showMessage("Penjaga memadamkan obor! Nyalakan lagi!");
            }
        }
    }

    private void fireRing(Boss boss, World world) {
        ProjectilePool pool = world.getService(ProjectilePool.class);
        if (pool == null) return;
        int count = 12;
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            pool.acquire(world).fire(boss.getCenterX(), boss.getCenterY(),
                    Math.cos(angle) * 140, Math.sin(angle) * 140);
        }
    }

    @Override
    public void onDamaged(Boss boss, World world) {
        if (boss.getHp() <= NEXT_PHASE_HP) boss.changePhase(new ChargePhase(), world);
    }
}
