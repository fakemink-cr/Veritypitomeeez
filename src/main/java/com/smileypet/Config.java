package com.smileypet;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("smileypet.properties");
    private static final Properties DATA = new Properties();

    static {
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) {
                DATA.load(r);
            } catch (Exception ignored) {
            }
        }
    }

    private static final java.util.Set<String> OFF_BY_DEFAULT = java.util.Set.of("fullbright", "optimization", "invhud", "swing");

    public static boolean on(String key) {
        String v = DATA.getProperty(key);
        return v == null ? !OFF_BY_DEFAULT.contains(key) : !"false".equals(v);
    }

    public static void toggle(String key) {
        DATA.setProperty(key, String.valueOf(!on(key)));
        save();
    }

    public static float num(String key, float fallback) {
        try {
            return Float.parseFloat(DATA.getProperty(key, String.valueOf(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Sliders call set() often, the file is written when the screen closes. */
    public static void set(String key, float value) {
        DATA.setProperty(key, String.valueOf(value));
    }

    public static void remove(String key) {
        DATA.remove(key);
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            DATA.store(w, "smileypet");
        } catch (Exception ignored) {
        }
    }
}
