package com.emberkeep.emberkeep.level;

import com.emberkeep.emberkeep.entity.Door;
import com.emberkeep.emberkeep.entity.MonsterFactory;
import com.emberkeep.emberkeep.entity.MonsterType;
import com.emberkeep.emberkeep.entity.ProjectilePool;

public class JembatanRuntuhLoader extends RoomLoader {
    @Override protected String getMapFile() { return "/maps/jembatan_runtuh.tmx"; }
    @Override protected int getRoomIndex() { return 2; }
    @Override protected String getRoomName() { return "Jembatan Runtuh"; }

    @Override
    protected void onObject(World world, String type, double px, double py) {
        switch (type) {
            case "Patrol" -> world.spawn(MonsterFactory.create(MonsterType.PATROL, px, py));
            case "Chaser" -> world.spawn(MonsterFactory.create(MonsterType.CHASER, px, py));
            case "Ranged" -> world.spawn(MonsterFactory.create(MonsterType.RANGED, px, py));
            case "Door" -> world.spawn(new Door(px, py));
            default -> System.out.println("[JembatanRuntuh] Class objek tidak dikenal: " + type);
        }
    }

    @Override
    protected void onRoomLoaded(World world) {
        world.putService(ProjectilePool.class, new ProjectilePool());
    }
}
