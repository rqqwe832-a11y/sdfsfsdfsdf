package ru.tablo;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("tablo.json");

    public int size = 75;          // размер в процентах
    public int background = 0;     // прозрачность фона: 0 — нет, 100 — как в игре
    public int x = 0;              // сдвиг: минус — влево
    public int y = 0;              // сдвиг: минус — вверх
    public boolean numbers = false;
    public boolean visible = true;

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config config = new Gson().fromJson(Files.readString(FILE), Config.class);
                if (config != null) return config;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[tablo] не удалось прочитать настройки: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (IOException e) {
            System.err.println("[tablo] не удалось сохранить настройки: " + e);
        }
    }
}
