package com.graphiceditor.prototype;

import java.awt.*;

public interface GraphicPrimitive extends Cloneable {
    void draw(Graphics2D graphics, Color color, int x, int y, int width, int height, boolean filled, int strokeWidth);

    GraphicPrimitive clone();
}