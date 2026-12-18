package de.hugofake;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

/** Liest config/hugofake.properties und lädt sie neu, sobald du sie speicherst. */
public final class FakeConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hugofake.properties");
    private static volatile Properties props = new Properties();
    private static long lastModified = -1;

    private static final String DEFAULTS = """
            # Nur für dich sichtbar. Datei speichern, dann ist es sofort im Spiel aktiv.
            enabled=true
            geld=1000000
            gems=500
            kills=42
            tode=7
            clan=HugoClan
            keyall=5m
            spielzeit=120h 30m
            """;

    private FakeConfig() {}

    public static void reloadIfChanged() {
        try {
            if (!Files.exists(FILE)) Files.writeString(FILE, DEFAULTS);
            long mod = Files.getLastModifiedTime(FILE).toMillis();
            if (mod == lastModified) return;
            Properties p = new Properties();
            try (var in = Files.newBufferedReader(FILE)) { p.load(in); }
            props = p;
            lastModified = mod;
        } catch (Exception ignored) {}
    }

    public static boolean enabled() {
        return Boolean.parseBoolean(props.getProperty("enabled", "true").trim());
    }

    /** Anzeigewert für eine Scoreboard-Zeile (label klein geschrieben) oder null. */
    public static String display(String label) {
        String v = props.getProperty(label.toLowerCase(Locale.ROOT));
        if (v == null) return null;
        v = v.trim();
        if (label.equalsIgnoreCase("geld")) {
            try { return formatMoney(Double.parseDouble(v)); } catch (NumberFormatException ignored) {}
        }
        return v;
    }

    private static String formatMoney(double d) {
        if (d >= 1_000_000_000) return String.format(Locale.ROOT, "%.2fB", d / 1_000_000_000);
        if (d >= 1_000_000) return String.format(Locale.ROOT, "%.2fM", d / 1_000_000);
        if (d >= 1_000) return String.format(Locale.ROOT, "%.2fk", d / 1_000);
        return String.valueOf((long) d);
    }
}
