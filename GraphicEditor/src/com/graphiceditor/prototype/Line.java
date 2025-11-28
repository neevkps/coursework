package com.graphiceditor.prototype;

import java.awt.*;

public class Line implements GraphicPrimitive {
    private int x1, y1, x2, y2;

    public Line(int x1, int y1, int x2, int y2) {
        this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2;
    }

    @Override
    public void draw(Graphics2D graphics, Color color, int x, int y, int width, int height, boolean filled, int strokeWidth) {
        graphics.setColor(color);
        graphics.setStroke(new BasicStroke(strokeWidth));
        graphics.drawLine(x1, y1, x2, y2);
    }

    @Override
    public GraphicPrimitive clone() {
        return new Line(x1, y1, x2, y2);
    }
}
