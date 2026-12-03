package com.emberkeep.emberkeep.level;

import com.emberkeep.emberkeep.core.GameConfig;
import com.emberkeep.emberkeep.entity.Entity;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlendMode;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Isi satu ruangan: petak-petak peta, semua objek di dalamnya, dan pencahayaannya. */
public class World {
    private static final int TILE = GameConfig.TILE;
    private static final Color FLOOR = Color.web("#2b2238");
    private static final Color FLOOR_LINE = Color.web("#33294a");
    private static final Color WALL = Color.web("#5a4a6e");
    private static final Color WALL_EDGE = Color.web("#7a6894");
    private static final Color PIT_EDGE = Color.web("#14101c");
    private static final Color CRACK = Color.web("#8a7aa8");

    // ===== Pencahayaan =====
    private static final int LIGHT_SCALE = 8;          // peta kegelapan dihitung 8x lebih kecil, lalu diperbesar halus
    private static final double AMBIENT = 0.22;        // terang dasar ruangan (0 = gelap total, 1 = terang penuh)
    private static final double MAX_DARKNESS = 0.86;
    private final WritableImage darknessMap =
            new WritableImage(GameConfig.WIDTH / LIGHT_SCALE, GameConfig.HEIGHT / LIGHT_SCALE);

    private final TileType[][] tiles = new TileType[GameConfig.ROWS][GameConfig.COLS];
    private final List<Entity> entities = new ArrayList<>();
    private final List<Entity> pending = new ArrayList<>();
    private final Map<Class<?>, Object> services = new HashMap<>();
    private TmxMap visualMap;   // gambar petak dari Tiled (null = pakai warna polos, tanpa pencahayaan)
    private int roomIndex;
    private String roomName = "";
    private double spawnX;
    private double spawnY;
    private boolean nextRoomRequested;

    public World() {
        clear();
    }

    public void clear() {
        for (int row = 0; row < GameConfig.ROWS; row++) {
            for (int col = 0; col < GameConfig.COLS; col++) {
                tiles[row][col] = TileType.FLOOR;
            }
        }
        entities.clear();
        pending.clear();
        services.clear();
        visualMap = null;
        nextRoomRequested = false;
    }

    // ===== Petak =====
    public TileType getTile(int col, int row) {
        if (col < 0 || row < 0 || col >= GameConfig.COLS || row >= GameConfig.ROWS) return TileType.WALL;
        return tiles[row][col];
    }

    public void setTile(int col, int row, TileType type) {
        if (col < 0 || row < 0 || col >= GameConfig.COLS || row >= GameConfig.ROWS) return;
        tiles[row][col] = type;
    }

    public TileType tileAtPixel(double px, double py) {
        return getTile((int) Math.floor(px / TILE), (int) Math.floor(py / TILE));
    }

    public boolean collidesWithWall(Rectangle2D box) { return anyCorner(box, TileType.WALL); }
    public boolean touchesPit(Rectangle2D box) { return anyCorner(box, TileType.PIT); }

    private boolean anyCorner(Rectangle2D b, TileType type) {
        double right = b.getMaxX() - 0.01;
        double bottom = b.getMaxY() - 0.01;
        return tileAtPixel(b.getMinX(), b.getMinY()) == type
                || tileAtPixel(right, b.getMinY()) == type
                || tileAtPixel(b.getMinX(), bottom) == type
                || tileAtPixel(right, bottom) == type;
    }

    public void setVisualMap(TmxMap map) { this.visualMap = map; }

    // ===== Objek =====
    /** Objek baru masuk antrean dulu, lalu ditambahkan di flushPending(). */
    public void spawn(Entity entity) { pending.add(entity); }

    public void flushPending() {
        entities.addAll(pending);
        pending.clear();
    }

    public <E extends Entity> List<E> getAll(Class<E> type) {
        List<E> result = new ArrayList<>();
        for (Entity e : entities) {
            if (e.isAlive() && type.isInstance(e)) result.add(type.cast(e));
        }
        return result;
    }

    public <E extends Entity> E getFirst(Class<E> type) {
        for (Entity e : entities) {
            if (e.isAlive() && type.isInstance(e)) return type.cast(e);
        }
        return null;
    }

    public void update(double dt) {
        flushPending();
        for (Entity e : new ArrayList<>(entities)) {
            if (e.isAlive()) e.update(this, dt);
        }
        entities.removeIf(e -> !e.isAlive());
        flushPending();
    }

    /** Urutan gambar: petak dasar → dekorasi → objek → pencahayaan. */
    public void render(GraphicsContext gc) {
        renderTiles(gc);
        for (Entity e : entities) {
            if (e.isAlive()) e.render(gc);
        }
        renderLighting(gc);
    }

    private void renderTiles(GraphicsContext gc) {
        Image tileset = visualMap != null ? visualMap.getTilesetImage() : null;
        for (int row = 0; row < GameConfig.ROWS; row++) {
            for (int col = 0; col < GameConfig.COLS; col++) {
                double px = col * TILE;
                double py = row * TILE;
                TileType type = tiles[row][col];

                // Petak masih sama seperti di Tiled → gambar semua layer (dasar + dekorasi) dari tileset
                if (tileset != null && type == visualMap.getTileType(col, row)) {
                    for (int layer = 0; layer < visualMap.getLayerCount(); layer++) {
                        int gid = visualMap.getGid(layer, col, row);
                        if (gid > 0) {
                            gc.drawImage(tileset, visualMap.getSourceX(gid), visualMap.getSourceY(gid), TILE, TILE,
                                    px, py, TILE, TILE);
                        }
                    }
                    continue;
                }

                // Petak berubah saat bermain (misalnya lantai retak runtuh) atau tanpa tileset → warna polos
                switch (type) {
                    case WALL -> {
                        gc.setFill(WALL);
                        gc.fillRect(px, py, TILE, TILE);
                        gc.setStroke(WALL_EDGE);
                        gc.strokeRect(px + 0.5, py + 0.5, TILE - 1, TILE - 1);
                    }
                    case PIT -> {
                        gc.setFill(Color.BLACK);
                        gc.fillRect(px, py, TILE, TILE);
                        gc.setFill(PIT_EDGE);
                        gc.fillRect(px, py, TILE, 4);
                    }
                    case CRACKED -> {
                        gc.setFill(FLOOR);
                        gc.fillRect(px, py, TILE, TILE);
                        gc.setStroke(CRACK);
                        gc.strokeLine(px + 6, py + 8, px + 16, py + 18);
                        gc.strokeLine(px + 16, py + 18, px + 26, py + 12);
                        gc.strokeLine(px + 16, py + 18, px + 14, py + 28);
                    }
                    default -> {
                        gc.setFill(FLOOR);
                        gc.fillRect(px, py, TILE, TILE);
                        gc.setStroke(FLOOR_LINE);
                        gc.strokeRect(px + 0.5, py + 0.5, TILE - 1, TILE - 1);
                    }
                }
            }
        }
    }

    /**
     * Pencahayaan: setiap titik layar dihitung seberapa terang (dari obor, lilin, anglo, dan Julia),
     * lalu area yang jauh dari cahaya ditutup lapisan gelap. Hasilnya area dekat cahaya tetap jelas,
     * area jauh menjadi gelap.
     */
    private void renderLighting(GraphicsContext gc) {
        if (visualMap == null) return;   // ruangan tanpa map Tiled tidak memakai pencahayaan

        List<double[]> sources = new ArrayList<>(visualMap.getLights());
        for (Entity e : entities) {
            if (e.isAlive() && e instanceof LightSource source && source.getLightRadius() > 0) {
                sources.add(new double[]{e.getCenterX(), e.getCenterY(), source.getLightRadius()});
            }
        }

        double time = System.nanoTime() / 1_000_000_000.0;
        double[] radius = new double[sources.size()];
        for (int i = 0; i < sources.size(); i++) {
            double[] s = sources.get(i);
            double flicker = 1 + 0.05 * Math.sin(time * 9 + s[0] * 0.13) + 0.03 * Math.sin(time * 23 + s[1]);
            radius[i] = s[2] * flicker;   // api sedikit berkedip
        }

        PixelWriter writer = darknessMap.getPixelWriter();
        int w = (int) darknessMap.getWidth();
        int h = (int) darknessMap.getHeight();
        for (int y = 0; y < h; y++) {
            double wy = y * LIGHT_SCALE + LIGHT_SCALE / 2.0;
            for (int x = 0; x < w; x++) {
                double wx = x * LIGHT_SCALE + LIGHT_SCALE / 2.0;
                double light = AMBIENT;
                for (int i = 0; i < radius.length; i++) {
                    double[] s = sources.get(i);
                    double d = Math.hypot(wx - s[0], wy - s[1]);
                    if (d < radius[i]) {
                        double f = 1 - d / radius[i];
                        light += f * f * 1.3;
                    }
                }
                double darkness = Math.max(0, Math.min(MAX_DARKNESS, 1 - light));
                int alpha = (int) (darkness * 255);
                writer.setArgb(x, y, (alpha << 24) | 0x0A0612);   // ungu sangat gelap
            }
        }
        gc.drawImage(darknessMap, 0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);

        // Rona hangat tipis di sekitar api
        gc.setGlobalBlendMode(BlendMode.ADD);
        for (int i = 0; i < radius.length; i++) {
            double[] s = sources.get(i);
            double r = radius[i] * 0.8;
            gc.setFill(new RadialGradient(0, 0, s[0], s[1], r, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.rgb(255, 140, 60, 0.12)), new Stop(1, Color.rgb(255, 140, 60, 0))));
            gc.fillOval(s[0] - r, s[1] - r, r * 2, r * 2);
        }
        gc.setGlobalBlendMode(BlendMode.SRC_OVER);
    }

    // ===== Layanan tambahan per ruangan (misalnya pool peluru) =====
    public <S> void putService(Class<S> type, S service) { services.put(type, service); }
    public <S> S getService(Class<S> type) { return type.cast(services.get(type)); }

    // ===== Info ruangan =====
    public int getRoomIndex() { return roomIndex; }
    public void setRoomIndex(int roomIndex) { this.roomIndex = roomIndex; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public void setSpawn(double x, double y) {
        spawnX = x;
        spawnY = y;
    }

    public double getSpawnX() { return spawnX; }
    public double getSpawnY() { return spawnY; }

    public void requestNextRoom() { nextRoomRequested = true; }
    public boolean isNextRoomRequested() { return nextRoomRequested; }
}
