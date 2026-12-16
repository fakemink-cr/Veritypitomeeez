package dev.temirlan.viewmodelplus.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ViewModelConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("viewmodelplus.json");
    private static ViewModelConfig INSTANCE = new ViewModelConfig();

    public Hand mainHand = new Hand(0.0, 0.0, 0.0, 1.0);
    public Hand offHand = new Hand(0.0, 0.0, 0.0, 1.0);
    public float opacity = 1.0f;
    public boolean particles = false;
    public boolean swayPulse = true;
    public float pulseStrength = 0.35f;

    public static ViewModelConfig get() {
        return INSTANCE;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                ViewModelConfig loaded = GSON.fromJson(Files.readString(FILE), ViewModelConfig.class);
                if (loaded != null) INSTANCE = loaded;
            }
        } catch (Exception exception) {
            System.err.println("[ViewModelPlus] Could not read config: " + exception.getMessage());
        }
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (IOException exception) {
            System.err.println("[ViewModelPlus] Could not save config: " + exception.getMessage());
        }
    }

    public static final class Hand {
        public double x;
        public double y;
        public double z;
        public double scale;

        public Hand(double x, double y, double z, double scale) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.scale = scale;
        }
    }
}
