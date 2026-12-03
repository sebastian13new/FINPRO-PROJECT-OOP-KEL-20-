package com.emberkeep.emberkeep.boss;

import com.emberkeep.emberkeep.core.EventType;
import com.emberkeep.emberkeep.core.GameEvent;
import com.emberkeep.emberkeep.core.GameManager;
import com.emberkeep.emberkeep.entity.Damageable;
import com.emberkeep.emberkeep.entity.Entity;
import com.emberkeep.emberkeep.entity.Player;
import com.emberkeep.emberkeep.level.World;
import com.emberkeep.emberkeep.ui.Sprites;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Boss extends Entity implements Damageable {
    public static final int MAX_HP = 30;

    private int hp = MAX_HP;
    private BossPhase phase;
    private boolean vulnerable;
    private boolean stunned;
    private double flashTimer;
    private double animTime;   // untuk animasi sprite
    private final double homeX;
    private final double homeY;

    public Boss(double tileX, double tileY) {
        super(tileX - 12, tileY - 12, 56, 56);
        homeX = x;
        homeY = y;
    }

    @Override
    public void update(World world, double dt) {
        if (phase == null) changePhase(new TorchPhase(), world);
        animTime += dt;
        flashTimer = Math.max(0, flashTimer - dt);
        phase.update(this, world, dt);

        if (!stunned) {
            Player player = world.getFirst(Player.class);
            if (player != null && intersects(player)) player.takeDamage(1);
        }
    }

    public void changePhase(BossPhase next, World world) {
        phase = next;
        next.enter(this, world);
    }

    /** Pukulan pedang: hanya berpengaruh kalau perisai sedang terbuka. */
    @Override
    public void takeHit(int damage, World world) {
        if (!vulnerable) return;
        applyDamage(damage, world);
    }

    /** Damage langsung (dipakai pantulan cermin di fase 3). */
    public void applyDamage(int damage, World world) {
        if (!isAlive()) return;
        hp = Math.max(0, hp - damage);
        flashTimer = 0.12;
        publishHp();
        if (hp == 0) {
            destroy();
            GameManager game = GameManager.getInstance();
            game.addScore(5000);
            game.getEventBus().publish(new GameEvent(EventType.GAME_WON));
        } else {
            phase.onDamaged(this, world);
        }
    }

    public void publishHp() {
        GameManager.getInstance().getEventBus()
                .publish(new GameEvent(EventType.BOSS_HP_CHANGED, hp * 100 / MAX_HP));
    }

    public boolean moveBy(double dx, double dy, World world) {
        Rectangle2D next = new Rectangle2D(x + dx, y + dy, width, height);
        if (world.collidesWithWall(next)) return false;
        x += dx;
        y += dy;
        return true;
    }

    public void returnHome() { setPosition(homeX, homeY); }

    public int getHp() { return hp; }
    public boolean isVulnerable() { return vulnerable; }
    public void setVulnerable(boolean vulnerable) { this.vulnerable = vulnerable; }
    public boolean isStunned() { return stunned; }
    public void setStunned(boolean stunned) { this.stunned = stunned; }

    @Override
    public void render(GraphicsContext gc) {
        if (phase != null) phase.render(this, gc);

        int frame = stunned ? 0 : ((int) (animTime * 3)) % 2;   // jubah berkibar pelan, diam saat pingsan
        if (flashTimer > 0) gc.setGlobalAlpha(0.4);             // berkedip saat terkena serangan
        boolean drawn = Sprites.drawBoss(gc, frame, getCenterX(), getCenterY());
        gc.setGlobalAlpha(1.0);

        if (!drawn) {                                           // cadangan kalau sprite tidak ada
            gc.setFill(flashTimer > 0 ? Color.WHITE : Color.web("#3b2257"));
            gc.fillOval(x, y, width, height);
            gc.setFill(Color.web("#ff4d6d"));
            gc.fillOval(x + 14, y + 18, 9, 7);
            gc.fillOval(x + 33, y + 18, 9, 7);
        }

        if (!vulnerable) {                                      // perisai bayangan
            gc.setStroke(Color.web("#9b59b6", 0.9));
            gc.setLineWidth(3);
            gc.strokeOval(x - 8, y - 8, width + 16, height + 16);
            gc.setLineWidth(1);
        }
        if (stunned) {                                          // bintang pusing
            gc.setFill(Color.web("#f2b544"));
            gc.fillOval(x + 8, y - 14, 8, 8);
            gc.fillOval(x + 24, y - 18, 8, 8);
            gc.fillOval(x + 40, y - 14, 8, 8);
        }
    }
}
