package com.graphiceditor.tools;

import java.awt.Color;

public interface ToolContext {

    Color getColor();
    int getStrokeWidth();
    boolean isFill();
    void repaint();
}