package com.farmlag;

import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public class FarmLag implements ModInitializer {
    private int ticks;

    @Override
    public void onInitialize() {
        Config.load();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (!Config.mergeItems || ++ticks % 20 != 0) return;
            for (ServerLevel level : server.getAllLevels()) merge(level);
        });
    }

    // Groups dropped items into 4x4x4 cells, then merges matching stacks that are within 2 blocks.
    private static void merge(ServerLevel level) {
        Map<String, List<ItemEntity>> cells = new HashMap<>();
        for (Entity e : level.getAllEntities()) {
            if (e instanceof ItemEntity item && item.isAlive() && !item.hasPickUpDelay()) {
                String key = (item.getBlockX() >> 2) + "," + (item.getBlockY() >> 2) + "," + (item.getBlockZ() >> 2);
                cells.computeIfAbsent(key, k -> new ArrayList<>()).add(item);
            }
        }
        for (List<ItemEntity> list : cells.values()) {
            for (int i = 0; i < list.size(); i++) {
                ItemEntity target = list.get(i);
                if (!target.isAlive()) continue;
                for (int j = i + 1; j < list.size(); j++) {
                    ItemEntity other = list.get(j);
                    ItemStack a = target.getItem();
                    ItemStack b = other.getItem();
                    int space = a.getMaxStackSize() - a.getCount();
                    if (space <= 0) break;
                    if (!other.isAlive() || target.distanceToSqr(other) > 4.0
                            || !ItemStack.isSameItemSameComponents(a, b)) continue;
                    int moved = Math.min(space, b.getCount());
                    target.setItem(a.copyWithCount(a.getCount() + moved));
                    if (moved == b.getCount()) other.discard();
                    else other.setItem(b.copyWithCount(b.getCount() - moved));
                }
            }
        }
    }
}
