package com.farmlag;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public static volatile boolean mergeItems = true;
    public static volatile boolean noRedstoneParticles = true;
    public static volatile boolean noParticles = false;
    public static volatile boolean fullbright = false;
    public static volatile boolean noRain = false;
    public static volatile boolean hud = true;
    public static volatile int orbDistance = 24;
    // Maximum piston extensions per game tick; 0 means no limit.
    public static volatile int pistonLimit = 0;
    // Per entity distances from lines like "entity.armor_stand=16" in the config file.
    public static final java.util.Map<String, Integer> perEntity = new java.util.concurrent.ConcurrentHashMap<>();
    // Render distance in blocks; 0 means vanilla (no limit from this mod).
    public static volatile int itemDistance = 24;
    public static volatile int mobDistance = 48;
    public static volatile int otherDistance = 32;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("farmlag.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        mergeItems = Boolean.parseBoolean(p.getProperty("mergeItems", "true"));
        noRedstoneParticles = Boolean.parseBoolean(p.getProperty("noRedstoneParticles", "true"));
        noParticles = Boolean.parseBoolean(p.getProperty("noParticles", "false"));
        fullbright = Boolean.parseBoolean(p.getProperty("fullbright", "false"));
        noRain = Boolean.parseBoolean(p.getProperty("noRain", "false"));
        hud = Boolean.parseBoolean(p.getProperty("hud", "true"));
        orbDistance = number(p, "orbDistance", 24);
        pistonLimit = number(p, "pistonLimit", 0);
        for (String key : p.stringPropertyNames()) {
            if (key.startsWith("entity.")) perEntity.put(key.substring(7), number(p, key, 0));
        }
        itemDistance = number(p, "itemDistance", 24);
        mobDistance = number(p, "mobDistance", 48);
        otherDistance = number(p, "otherDistance", 32);
    }

    private static int number(Properties p, String key, int fallback) {
        try {
            return Integer.parseInt(p.getProperty(key, String.valueOf(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("mergeItems", String.valueOf(mergeItems));
        p.setProperty("noRedstoneParticles", String.valueOf(noRedstoneParticles));
        p.setProperty("noParticles", String.valueOf(noParticles));
        p.setProperty("fullbright", String.valueOf(fullbright));
        p.setProperty("noRain", String.valueOf(noRain));
        p.setProperty("hud", String.valueOf(hud));
        p.setProperty("orbDistance", String.valueOf(orbDistance));
        p.setProperty("pistonLimit", String.valueOf(pistonLimit));
        perEntity.forEach((name, value) -> p.setProperty("entity." + name, String.valueOf(value)));
        p.setProperty("itemDistance", String.valueOf(itemDistance));
        p.setProperty("mobDistance", String.valueOf(mobDistance));
        p.setProperty("otherDistance", String.valueOf(otherDistance));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Farm Lag Reducer");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
