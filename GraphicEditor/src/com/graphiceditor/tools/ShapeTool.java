package com.graphiceditor.tools;

import com.graphiceditor.canvas.Layer;
import com.graphiceditor.prototype.Circle;
import com.graphiceditor.prototype.Line;
import com.graphiceditor.prototype.Rectangle;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

public class ShapeTool implements Tool {
    private String shapeType;
    private Point startPoint = null;
    private Point currentPoint = null;

    public ShapeTool(String shapeType) {
        this.shapeType = shapeType;
    }

    @Override
    public void onMousePressed(MouseEvent e, Layer layer, ToolContext context) {
        startPoint = e.getPoint();
        currentPoint = startPoint;
        context.repaint();
    }

    @Override
    public void onMouseDragged(MouseEvent e, Layer layer, ToolContext context) {
        currentPoint = e.getPoint();
        context.repaint();
    }

    @Override
    public void onMouseReleased(MouseEvent e, Layer layer, ToolContext context) {
        if (startPoint != null && currentPoint != null) {

            int x = Math.min(startPoint.x, currentPoint.x);
            int y = Math.min(startPoint.y, currentPoint.y);
            int w = Math.abs(startPoint.x - currentPoint.x);
            int h = Math.abs(startPoint.y - currentPoint.y);

            switch (shapeType) {
                case "Line" -> layer.addShape(
                        new Line(startPoint.x, startPoint.y, currentPoint.x, currentPoint.y),
                        context.getColor(), x, y, w, h, false, context.getStrokeWidth());

                case "Rectangle" -> layer.addShape(
                        new Rectangle(), context.getColor(), x, y, w, h, context.isFill(), context.getStrokeWidth());

                case "Circle" -> layer.addShape(
                        new Circle(), context.getColor(), x, y, w, h, context.isFill(), context.getStrokeWidth());
            }
        }

        startPoint = null;
        currentPoint = null;
        context.repaint();
    }

    @Override
    public void drawPreview(Graphics2D g, ToolContext context) {
        if (startPoint != null && currentPoint != null) {
            int x = Math.min(startPoint.x, currentPoint.x);
            int y = Math.min(startPoint.y, currentPoint.y);
            int w = Math.abs(startPoint.x - currentPoint.x);
            int h = Math.abs(startPoint.y - currentPoint.y);

            switch (shapeType) {
                case "Line" -> g.drawLine(startPoint.x, startPoint.y, currentPoint.x, currentPoint.y);

                case "Rectangle" -> {
                    if (context.isFill()) {
                        g.fillRect(x, y, w, h);
                    } else {
                        g.drawRect(x, y, w, h);
                    }
                }

                case "Circle" -> {
                    if (context.isFill()) {
                        g.fillOval(x, y, w, h);
                    } else {
                        g.drawOval(x, y, w, h);
                    }
                }
            }
        }
    }

    @Override public void onKeyTyped(KeyEvent e, Layer layer, ToolContext context) {}
}