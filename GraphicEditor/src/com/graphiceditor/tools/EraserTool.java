package com.graphiceditor.tools;

import com.graphiceditor.canvas.Layer;
import com.graphiceditor.prototype.EraserPath;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

public class EraserTool implements Tool {
    private EraserPath currentEraserPath;
    private Point lastPoint;

    @Override
    public void onMousePressed(MouseEvent e, Layer layer, ToolContext context) {
        currentEraserPath = new EraserPath();
        lastPoint = e.getPoint();
        currentEraserPath.addPoint(lastPoint);
    }

    @Override
    public void onMouseDragged(MouseEvent e, Layer layer, ToolContext context) {
        if (currentEraserPath == null) return;

        Point currentPoint = e.getPoint();
        currentEraserPath.addPoint(currentPoint);

        Graphics2D g2 = layer.getImage().createGraphics();

        g2.setComposite(AlphaComposite.Clear);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setStroke(new BasicStroke(context.getStrokeWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        g2.drawLine(lastPoint.x, lastPoint.y, currentPoint.x, currentPoint.y);
        g2.dispose();

        lastPoint = currentPoint;
        context.repaint();
    }

    @Override
    public void onMouseReleased(MouseEvent e, Layer layer, ToolContext context) {
        if (currentEraserPath != null) {
            currentEraserPath.addPoint(e.getPoint());


            layer.addShape(currentEraserPath, null, 0, 0, 0, 0, false, context.getStrokeWidth());

            currentEraserPath = null;
        }
        context.repaint();
    }

    @Override
    public void drawPreview(Graphics2D g, ToolContext context) {

    }

    @Override public void onKeyTyped(KeyEvent e, Layer layer, ToolContext context) {}
}