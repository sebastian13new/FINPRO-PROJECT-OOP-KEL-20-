package com.emberkeep.emberkeep.boss;

import com.emberkeep.emberkeep.core.GameConfig;
import com.emberkeep.emberkeep.core.GameManager;
import com.emberkeep.emberkeep.entity.Player;
import com.emberkeep.emberkeep.level.TileType;
import com.emberkeep.emberkeep.level.World;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Fase 2: boss menyeruduk. Kalau menabrak lantai retak, lantai runtuh dan boss pingsan. */
public class ChargePhase implements BossPhase {
    private enum Step { AIM, CHARGE, STUNNED, RECOVER }

    private static final int NEXT_PHASE_HP = 10;
    private static final double CHARGE_SPEED = 330;

    private Step step = Step.AIM;
    private double timer = 1.2;
    private double targetX;
    private double targetY;
    private double dirX;
    private double dirY;

    @Override
    public void enter(Boss boss, World world) {
        boss.setVulnerable(false);
        boss.setStunned(false);
        boss.returnHome();
        GameManager.getInstance().showMessage("FASE 2: Pancing Penjaga menyeruduk ke lantai retak!");
    }

    @Override
    public void update(Boss boss, World world, double dt) {
        timer -= dt;
        switch (step) {
            case AIM -> {
                Player player = world.getFirst(Player.class);
                if (player != null) {
                    targetX = player.getCenterX();
                    targetY = player.getCenterY();
                }
                if (timer <= 0) {
                    double dx = targetX - boss.getCenterX();
                    double dy = targetY - boss.getCenterY();
                    double length = Math.max(1, Math.hypot(dx, dy));
                    dirX = dx / length;
                    dirY = dy / length;
                    step = Step.CHARGE;
                    timer = 2.0;
                }
            }
            case CHARGE -> {
                double distance = CHARGE_SPEED * dt;
                boolean movedX = boss.moveBy(dirX * distance, 0, world);
                boolean movedY = boss.moveBy(0, dirY * distance, world);
                if (breakCrackedFloor(boss, world)) {
                    boss.setStunned(true);
                    boss.setVulnerable(true);
                    step = Step.STUNNED;
                    timer = 3.0;
                    GameManager.getInstance().showMessage("Lantai runtuh! Penjaga terjerembap, serang!");
                } else if ((!movedX && !movedY) || timer <= 0) {
                    step = Step.RECOVER;
                    timer = 0.8;
                }
            }
            case STUNNED -> {
                if (timer <= 0) {
                    boss.setStunned(false);
                    boss.setVulnerable(false);
                    boss.returnHome();
                    step = Step.AIM;
                    timer = 1.2;
                }
            }
            case RECOVER -> {
                if (timer <= 0) {
                    boss.returnHome();
                    step = Step.AIM;
                    timer = 1.2;
                }
            }
        }
    }

    /** Mengubah lantai retak di bawah boss menjadi lubang. Hasilnya true kalau ada yang runtuh. */
    private boolean breakCrackedFloor(Boss boss, World world) {
        int tile = GameConfig.TILE;
        int col0 = (int) (boss.getX() / tile);
        int col1 = (int) ((boss.getX() + boss.getWidth() - 1) / tile);
        int row0 = (int) (boss.getY() / tile);
        int row1 = (int) ((boss.getY() + boss.getHeight() - 1) / tile);
        boolean found = false;
        for (int row = row0; row <= row1; row++) {
            for (int col = col0; col <= col1; col++) {
                if (world.getTile(col, row) == TileType.CRACKED) {
                    world.setTile(col, row, TileType.PIT);
                    found = true;
                }
            }
        }
        return found;
    }

    @Override
    public void onDamaged(Boss boss, World world) {
        if (boss.getHp() <= NEXT_PHASE_HP) {
            boss.setStunned(false);
            boss.changePhase(new MirrorPhase(), world);
        }
    }

    /** Garis merah = arah serudukan berikutnya, supaya pemain bisa bersiap. */
    @Override
    public void render(Boss boss, GraphicsContext gc) {
        if (step != Step.AIM) return;
        gc.setStroke(Color.web("#ff4d6d", 0.7));
        gc.setLineWidth(3);
        gc.strokeLine(boss.getCenterX(), boss.getCenterY(), targetX, targetY);
        gc.setLineWidth(1);
    }
}
