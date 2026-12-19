package com.smileypet;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** values[hand][0..3] = x, y, z, scale; hand 0 = main, 1 = off */
public final class HandConfig {
    public static final float[][] values = {{0, 0, 0, 1}, {0, 0, 0, 1}};
    public static final boolean[] glint = {false, false};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("smileypet-hands.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            for (int h = 0; h < 2; h++) {
                for (int i = 0; i < 4; i++) {
                    values[h][i] = Float.parseFloat(p.getProperty(h + "." + i, String.valueOf(values[h][i])));
                }
                glint[h] = Boolean.parseBoolean(p.getProperty(h + ".glint", "false"));
            }
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (int h = 0; h < 2; h++) {
            for (int i = 0; i < 4; i++) p.setProperty(h + "." + i, String.valueOf(values[h][i]));
            p.setProperty(h + ".glint", String.valueOf(glint[h]));
        }
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "hand settings");
        } catch (Exception ignored) {
        }
    }
}
