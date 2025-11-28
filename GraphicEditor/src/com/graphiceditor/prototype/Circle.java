package com.graphiceditor.prototype;

import java.awt.*;

public class Circle implements GraphicPrimitive {


    @Override
    public void draw(Graphics2D graphics, Color color, int x, int y, int width, int height, boolean filled, int strokeWidth) {
        graphics.setColor(color);
        graphics.setStroke(new BasicStroke(strokeWidth));
        if (filled) {
            graphics.fillOval(x, y, width, height);
        } else {
            graphics.drawOval(x, y, width, height);
        }
    }


    @Override
    public GraphicPrimitive clone() {
        return new Circle();
    }
}
