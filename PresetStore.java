package de.fightpreset;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class PresetStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static class Data {
        public boolean enabled = true;
        public int active = -1;
        public List<Preset> presets = new ArrayList<>();
    }

    public static Data data = new Data();

    private PresetStore() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("fightpreset.json");
    }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                Data d = GSON.fromJson(Files.readString(f), Data.class);
                if (d != null) data = d;
            }
        } catch (Exception e) {
            System.err.println("[FightPreset] Konnte Config nicht laden: " + e);
        }
        if (data.presets == null) data.presets = new ArrayList<>();
        for (Preset p : data.presets) p.sanitize();
        if (data.active >= data.presets.size()) data.active = -1;
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(data));
        } catch (Exception e) {
            System.err.println("[FightPreset] Konnte Config nicht speichern: " + e);
        }
    }

    public static Preset active() {
        if (data.active < 0 || data.active >= data.presets.size()) return null;
        return data.presets.get(data.active);
    }
}
