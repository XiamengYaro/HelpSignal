package com.xmcraft.helpsignal.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class TextUtil {

    private static final LegacyComponentSerializer AMPERSAND =
            LegacyComponentSerializer.legacyAmpersand();
    private static final LegacyComponentSerializer SECTION =
            LegacyComponentSerializer.legacySection();
    private static final PlainTextComponentSerializer PLAIN =
            PlainTextComponentSerializer.plainText();

    private TextUtil() {
    }

    public static Component fromConfig(String value) {
        return AMPERSAND.deserialize(value == null ? "" : value);
    }

    public static Component fromColored(String value) {
        return SECTION.deserialize(value == null ? "" : value);
    }

    public static String colorize(String value) {
        return SECTION.serialize(AMPERSAND.deserialize(value == null ? "" : value));
    }

    public static String plainText(String value) {
        return PLAIN.serialize(AMPERSAND.deserialize(value == null ? "" : value));
    }
}
