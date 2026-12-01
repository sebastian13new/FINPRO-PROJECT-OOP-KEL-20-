package com.emberkeep.emberkeep.boss;

import com.emberkeep.emberkeep.core.GameManager;
import com.emberkeep.emberkeep.entity.Player;
import com.emberkeep.emberkeep.level.World;

/** Fase 3: hanya bisa dilukai oleh bola bayangan yang dipantulkan cermin. */
public class MirrorPhase implements BossPhase {
    private double fireTimer = 2.0;
    private int hitDamage;

    @Override
    public void enter(Boss boss, World world) {
        boss.setVulnerable(false);
        boss.setStunned(false);
        boss.returnHome();
        hitDamage = Math.max(1, (boss.getHp() + 2) / 3);   // 3 pantulan untuk menang
        GameManager.getInstance().showMessage("FASE 3: Putar cermin (E) ke ATAS untuk memantulkan sinar!");
    }

    @Override
    public void update(Boss boss, World world, double dt) {
        fireTimer -= dt;
        if (fireTimer > 0) return;
        Player player = world.getFirst(Player.class);
        if (player != null) {
            double dx = player.getCenterX() - boss.getCenterX();
            double dy = player.getCenterY() - boss.getCenterY();
            double length = Math.max(1, Math.hypot(dx, dy));
            world.spawn(new ShadowOrb(boss.getCenterX(), boss.getCenterY(),
                    dx / length * 150, dy / length * 150, hitDamage));
        }
        fireTimer = 2.2;
    }
}
