package com.emberkeep.emberkeep.boss;

import com.emberkeep.emberkeep.core.GameManager;
import com.emberkeep.emberkeep.entity.Entity;
import com.emberkeep.emberkeep.entity.Interactable;
import com.emberkeep.emberkeep.entity.Player;
import com.emberkeep.emberkeep.level.World;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Mirror extends Entity implements Interactable {
    private static final String[] NAMES = {"ATAS", "KANAN", "BAWAH", "KIRI"};
    private int direction = 1;   // 0=atas, 1=kanan, 2=bawah, 3=kiri

    public Mirror(double x, double y) {
        super(x + 4, y + 2, 24, 28);
    }

    @Override
    public void interact(Player player, World world) {
        direction = (direction + 1) % 4;
        GameManager.getInstance().showMessage("Cermin menghadap " + NAMES[direction]);
    }

    /** Hanya cermin yang menghadap ATAS (ke arah singgasana) yang memantulkan sinar ke boss. */
    public boolean facesUp() { return direction == 0; }

    @Override
    public void update(World world, double dt) { }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#6c5a9c"));
        gc.fillRect(x, y, width, height);
        gc.setFill(Color.web("#d9e3f0"));
        gc.fillRect(x + 3, y + 3, width - 6, height - 6);

        double cx = x + width / 2;
        double cy = y + height / 2;
        double s = 6;
        gc.setFill(Color.web("#3b2257"));
        switch (direction) {
            case 0 -> gc.fillPolygon(new double[]{cx, cx - s, cx + s}, new double[]{cy - s, cy + s, cy + s}, 3);
            case 1 -> gc.fillPolygon(new double[]{cx + s, cx - s, cx - s}, new double[]{cy, cy - s, cy + s}, 3);
            case 2 -> gc.fillPolygon(new double[]{cx, cx - s, cx + s}, new double[]{cy + s, cy - s, cy - s}, 3);
            default -> gc.fillPolygon(new double[]{cx - s, cx + s, cx + s}, new double[]{cy, cy - s, cy + s}, 3);
        }
    }
}
