package com.graphiceditor.prototype;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EraserPath implements GraphicPrimitive {
    private List<Point> points = new ArrayList<>();

    public void addPoint(Point p) {
        points.add(p);
    }

    @Override
    public void draw(Graphics2D g, Color c, int x, int y, int w, int h, boolean filled, int strokeWidth) {
        if (points.size() < 2) return;

        Composite originalComposite = g.getComposite();
        Stroke originalStroke = g.getStroke();

        g.setComposite(AlphaComposite.Clear);

        g.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        for (int i = 0; i < points.size() - 1; i++) {
            Point p1 = points.get(i);
            Point p2 = points.get(i + 1);
            g.drawLine(p1.x, p1.y, p2.x, p2.y);
        }

        g.setComposite(originalComposite);
        g.setStroke(originalStroke);
    }

    @Override
    public GraphicPrimitive clone() {
        return null;
    }
}