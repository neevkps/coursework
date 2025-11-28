package com.graphiceditor.ColorPanel;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

public class ColorFactory {
    private static final Map<String, Color> colors = new HashMap<>();
    public static Color getColor(String colorCode) {
        if (!colors.containsKey(colorCode)) {
            colors.put(colorCode, Color.decode(colorCode));
        }
        return colors.get(colorCode);
    }
}


