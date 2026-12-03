package com.emberkeep.emberkeep.boss;

import com.emberkeep.emberkeep.core.GameManager;
import com.emberkeep.emberkeep.core.SoundManager;
import com.emberkeep.emberkeep.entity.Entity;
import com.emberkeep.emberkeep.entity.Interactable;
import com.emberkeep.emberkeep.entity.Player;
import com.emberkeep.emberkeep.level.LightSource;
import com.emberkeep.emberkeep.level.World;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Torch extends Entity implements Interactable, LightSource {
    private boolean lit;
    private double time;

    public Torch(double x, double y) {
        super(x + 10, y + 6, 12, 22);
    }

    @Override
    public void interact(Player player, World world) {
        if (lit) return;
        lit = true;
        SoundManager.getInstance().playSfx("sfx_torch.wav");
        GameManager.getInstance().showMessage("Obor menyala!");
    }

    public void extinguish() { lit = false; }
    public boolean isLit() { return lit; }

    /** Obor yang menyala ikut menerangi ruangan. */
    @Override
    public double getLightRadius() { return lit ? 170 : 0; }

    @Override
    public void update(World world, double dt) { time += dt; }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#8a4b2a"));
        gc.fillRect(x + 3, y + 8, 6, 14);
        gc.setFill(Color.web("#5a4a6e"));
        gc.fillRect(x, y + 6, width, 4);
        if (lit) {
            double flicker = Math.sin(time * 12) * 2;
            gc.setFill(Color.web("#ff9a3c"));
            gc.fillOval(x, y - 6 + flicker, width, 14);
            gc.setFill(Color.web("#ffe9a8"));
            gc.fillOval(x + 3, y - 1 + flicker, 6, 7);
        } else {
            gc.setFill(Color.web("#6e6878"));
            gc.fillOval(x + 3, y, 6, 6);
        }
    }
}
