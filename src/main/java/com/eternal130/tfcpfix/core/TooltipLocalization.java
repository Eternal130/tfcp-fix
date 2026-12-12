package com.eternal130.tfcpfix.core;

import com.dunk.tfc.Core.TFC_Core;

/**
 * Translates the hard-coded stone, soil and metal names that TFC adds to item
 * tooltips. The language keys are shipped in the fixed en_US/zh_CN overlay.
 */
public final class TooltipLocalization {
    private TooltipLocalization() {
    }

    /**
     * Returns the language key for a tooltip line, or null when the line does
     * not have the formatting shape used by the hard-coded TFC names.
     */
    public static String keyFor(String line) {
        if (line == null || line.length() < 3 || line.charAt(0) != '\u00a7') {
            return null;
        }
        int bodyStart = 0;
        while (bodyStart + 1 < line.length() && line.charAt(bodyStart) == '\u00a7') {
            bodyStart += 2;
        }
        String body = line.substring(bodyStart);
        if (body.isEmpty()) {
            return null;
        }
        // Alloy lines are "<metal> <color><percent>" and the metal name can
        // contain spaces ("Black Bronze"). Stone names can also contain
        // spaces ("Rock Salt"), so only split when another color code follows.
        int trailingFormat = body.indexOf(" \u00a7");
        if (trailingFormat > 0) {
            return body.substring(0, trailingFormat) + ".name";
        }
        return body + ".name";
    }

    /**
     * Translates a plain WAILA tip line such as {@code Granite} when the
     * corresponding {@code <name>.name} key exists.
     */
    public static String localizePlain(String line) {
        if (line == null || line.isEmpty()) {
            return line;
        }
        String key = line + ".name";
        String translated = TFC_Core.translate(key);
        if (translated == null || translated.isEmpty() || key.equals(translated)) {
            return line;
        }
        return translated;
    }

    /**
     * Replaces a hard-coded TFC name with its translated value while keeping
     * the original color prefix and any trailing text.
     */
    public static String localize(String line) {
        String key = keyFor(line);
        if (key == null) {
            return line;
        }
        String translated = TFC_Core.translate(key);
        if (translated == null || translated.isEmpty() || key.equals(translated)) {
            return line;
        }
        int bodyStart = 0;
        while (bodyStart + 1 < line.length() && line.charAt(bodyStart) == '\u00a7') {
            bodyStart += 2;
        }
        String name = key.substring(0, key.length() - ".name".length());
        String body = line.substring(bodyStart);
        if (!body.startsWith(name)) {
            return line;
        }
        return line.substring(0, bodyStart) + translated + body.substring(name.length());
    }
}
