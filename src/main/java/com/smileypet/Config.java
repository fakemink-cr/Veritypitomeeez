package com.smileypet;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** On/off switches, everything is on by default. */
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

    public static boolean on(String key) {
        return !"false".equals(DATA.getProperty(key));
    }

    public static void toggle(String key) {
        DATA.setProperty(key, String.valueOf(!on(key)));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            DATA.store(w, "switches");
        } catch (Exception ignored) {
        }
    }
}
