package de.hugofake;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Ersetzt nur den Wert hinter "Geld", "Kills" usw. und behält Icon und Farben. */
public final class LineRewriter {
    private static final Pattern LINE = Pattern.compile(
            "^([^\\p{L}]*)(Geld|Gems|Kills|Tode|Clan|Keyall|Spielzeit)(\\s+)(.+)$",
            Pattern.CASE_INSENSITIVE);

    private LineRewriter() {}

    /** Gibt die neue Zeile zurück, oder null wenn die Zeile nicht angefasst wird. */
    public static Component rewrite(Component original) {
        List<Style> styles = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        original.visit((style, text) -> {
            for (int i = 0; i < text.length(); i++) styles.add(style);
            sb.append(text);
            return Optional.empty();
        }, Style.EMPTY);

        Matcher m = LINE.matcher(sb);
        if (!m.matches()) return null;

        String label = m.group(2).toLowerCase(Locale.ROOT);
        String value = FakeConfig.display(label);
        if (value == null) return null;

        int valueStart = m.start(4);
        MutableComponent out = Component.empty();

        // Vorderer Teil (Icon + Label) bleibt exakt wie er ist
        int runStart = 0;
        for (int i = 1; i <= valueStart; i++) {
            if (i == valueStart || !styles.get(i).equals(styles.get(runStart))) {
                out.append(Component.literal(sb.substring(runStart, i)).withStyle(styles.get(runStart)));
                runStart = i;
            }
        }
        // Neuer Wert mit der Farbe des alten Werts
        Style valueStyle = styles.get(valueStart);
        out.append(Component.literal(value).withStyle(valueStyle));
        return out;
    }
}
