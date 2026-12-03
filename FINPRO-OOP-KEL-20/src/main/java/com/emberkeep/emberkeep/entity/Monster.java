package com.emberkeep.emberkeep.entity;

import com.emberkeep.emberkeep.ai.MonsterStrategy;
import com.emberkeep.emberkeep.core.EventType;
import com.emberkeep.emberkeep.core.GameEvent;
import com.emberkeep.emberkeep.core.GameManager;
import com.emberkeep.emberkeep.level.World;
import com.emberkeep.emberkeep.ui.Sprites;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Monster extends Entity implements Damageable {
    private final MonsterType type;
    private final MonsterStrategy strategy;
    private final double speed;
    private final Color color;
    private int hp;
    private double dirX = 1;
    private double cooldown;
    private double flashTimer;
    private double animTime;   // untuk animasi sprite

    public Monster(double x, double y, MonsterType type, int hp, double speed, Color color, MonsterStrategy strategy) {
        super(x + 5, y + 5, 22, 22);
        this.type = type;
        this.hp = hp;
        this.speed = speed;
        this.color = color;
        this.strategy = strategy;
    }

    @Override
    public void update(World world, double dt) {
        animTime += dt;
        cooldown = Math.max(0, cooldown - dt);
        flashTimer = Math.max(0, flashTimer - dt);
        strategy.update(this, world, dt);

        Player player = world.getFirst(Player.class);
        if (player != null && intersects(player)) {
            player.takeDamage(1);
        }
    }

    /** Bergerak kalau tidak menabrak dinding dan tidak masuk lubang. */
    public boolean moveBy(double dx, double dy, World world) {
        Rectangle2D next = new Rectangle2D(x + dx, y + dy, width, height);
        if (world.collidesWithWall(next) || world.touchesPit(next)) return false;
        x += dx;
        y += dy;
        return true;
    }

    @Override
    public void takeHit(int damage, World world) {
        hp -= damage;
        flashTimer = 0.1;
        if (hp <= 0) die(world);
    }

    private void die(World world) {
        destroy();
        GameManager game = GameManager.getInstance();
        game.addKill();
        game.addScore(type.getScore());
        game.getEventBus().publish(new GameEvent(EventType.MONSTER_KILLED));

        boolean lastMonster = world.getAll(Monster.class).isEmpty();
        if (lastMonster) {
            world.spawn(ItemFactory.create(ItemType.KEY, x - 5, y - 5));
            game.showMessage("Monster terakhir menjatuhkan KUNCI!");
        } else {
            Item drop = ItemFactory.randomDrop(x - 5, y - 5);
            if (drop != null) world.spawn(drop);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        int row = switch (type) {
            case PATROL -> 0;   // slime
            case CHASER -> 1;   // kelelawar
            case RANGED -> 2;   // hantu penyihir
        };
        double speedOfAnimation = (type == MonsterType.CHASER) ? 8 : 4;   // sayap kelelawar lebih cepat
        int frame = ((int) (animTime * speedOfAnimation)) % 2;

        if (flashTimer > 0) gc.setGlobalAlpha(0.4);          // berkedip saat terkena pedang
        boolean drawn = Sprites.drawMonster(gc, row, frame, getCenterX(), getCenterY());
        gc.setGlobalAlpha(1.0);

        if (!drawn) {                                        // cadangan kalau sprite tidak ada
            gc.setFill(flashTimer > 0 ? Color.WHITE : color);
            gc.fillOval(x, y, width, height);
            gc.setFill(Color.BLACK);
            gc.fillOval(x + 5, y + 7, 4, 5);
            gc.fillOval(x + 13, y + 7, 4, 5);
        }
    }

    public double getSpeed() { return speed; }
    public double getDirX() { return dirX; }
    public void setDirX(double dirX) { this.dirX = dirX; }
    public double getCooldown() { return cooldown; }
    public void setCooldown(double cooldown) { this.cooldown = cooldown; }
    public MonsterType getType() { return type; }
}
