package com.bombamod;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Proste ustawienia wyglądu napisu "BOMBA <sekundy>" nad głową gracza.
 * Zapisywane w pliku config/bombamod.properties, żeby przetrwały restart gry.
 */
public final class BombaConfig {

    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("bombamod.properties");

    public static int textColor = 0xFF5555; // domyślnie czerwony
    public static boolean bold = true;

    private BombaConfig() {
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            return;
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            textColor = Integer.decode(p.getProperty("textColor", "0xFF5555"));
            bold = Boolean.parseBoolean(p.getProperty("bold", "true"));
        } catch (IOException | NumberFormatException e) {
            // W razie problemu zostają wartości domyślne.
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("textColor", "0x" + Integer.toHexString(textColor));
        p.setProperty("bold", Boolean.toString(bold));
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "Ustawienia BombaMod");
        } catch (IOException e) {
            // Brak zapisu nie powinien wywalać gry.
        }
    }
}
