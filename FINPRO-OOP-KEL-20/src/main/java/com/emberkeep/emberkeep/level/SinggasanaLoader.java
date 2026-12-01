package com.emberkeep.emberkeep.level;

import com.emberkeep.emberkeep.boss.Boss;
import com.emberkeep.emberkeep.boss.Mirror;
import com.emberkeep.emberkeep.boss.Torch;
import com.emberkeep.emberkeep.entity.ProjectilePool;

public class SinggasanaLoader extends RoomLoader {
    @Override protected String getMapFile() { return "/maps/singgasana_bayangan.tmx"; }
    @Override protected int getRoomIndex() { return 3; }
    @Override protected String getRoomName() { return "Singgasana Bayangan"; }

    @Override
    protected void onObject(World world, String type, double px, double py) {
        switch (type) {
            case "Torch" -> world.spawn(new Torch(px, py));
            case "Mirror" -> world.spawn(new Mirror(px, py));
            case "Boss" -> world.spawn(new Boss(px, py));
            default -> System.out.println("[Singgasana] Class objek tidak dikenal: " + type);
        }
    }

    @Override
    protected void onRoomLoaded(World world) {
        world.putService(ProjectilePool.class, new ProjectilePool());
        Boss boss = world.getFirst(Boss.class);
        if (boss != null) boss.publishHp();   // menampilkan bar HP boss di HUD
    }
}
