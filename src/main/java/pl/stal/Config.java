package pl.stal;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

class Config {
    static int place = 3, open = 4, close = 8; // w tickach
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("stalaktyty.properties");

    static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            place = Integer.parseInt(p.getProperty("place", "3"));
            open = Integer.parseInt(p.getProperty("open", "4"));
            close = Integer.parseInt(p.getProperty("close", "8"));
        } catch (IOException | NumberFormatException ignored) {}
    }

    static void save() {
        Properties p = new Properties();
        p.setProperty("place", "" + place);
        p.setProperty("open", "" + open);
        p.setProperty("close", "" + close);
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, null); }
        catch (IOException ignored) {}
    }
}
