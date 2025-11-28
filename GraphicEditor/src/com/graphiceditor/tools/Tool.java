package com.graphiceditor.tools;

import com.graphiceditor.canvas.Layer;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

public interface Tool {
    void onMousePressed(MouseEvent e, Layer layer, ToolContext context);
    void onMouseReleased(MouseEvent e, Layer layer, ToolContext context);
    void onMouseDragged(MouseEvent e, Layer layer, ToolContext context);
    void onKeyTyped(KeyEvent e, Layer layer, ToolContext context);
    void drawPreview(Graphics2D g, ToolContext context);
}