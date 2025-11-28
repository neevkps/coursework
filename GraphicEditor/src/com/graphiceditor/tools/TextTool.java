package com.graphiceditor.tools;

import com.graphiceditor.canvas.Layer;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

public class TextTool implements Tool {
    private String currentText = "";
    private boolean isTyping = false;
    private Point startPoint = null;

    @Override
    public void onMousePressed(MouseEvent e, Layer layer, ToolContext context) {
        if (isTyping) {
            commitText(layer, context.getColor());
        }

        startPoint = e.getPoint();
        currentText = "";
        isTyping = true;

        context.repaint();
    }

    @Override
    public void onKeyTyped(KeyEvent e, Layer layer, ToolContext context) {
        if (!isTyping) return;

        char c = e.getKeyChar();

        if (c == KeyEvent.VK_ENTER) {
            commitText(layer, context.getColor());

        } else if (c == KeyEvent.VK_BACK_SPACE) {
            if (currentText.length() > 0) {
                currentText = currentText.substring(0, currentText.length() - 1);
            }

        } else if (!Character.isISOControl(c)) {
            currentText += c;
        }

        context.repaint();
    }

    @Override
    public void drawPreview(Graphics2D g, ToolContext context) {

        if (isTyping && startPoint != null) {
            g.setColor(context.getColor()); // Використовуємо поточний колір
            g.setFont(new Font("Segoe UI", Font.PLAIN, 24));
            g.drawString(currentText + "|", startPoint.x, startPoint.y);
        }
    }

    private void commitText(Layer layer, Color color) {
        if (!currentText.isEmpty() && startPoint != null) {
            layer.addText(currentText, color, startPoint.x, startPoint.y);
        }
        currentText = "";
        isTyping = false;
    }

    @Override public void onMouseReleased(MouseEvent e, Layer layer, ToolContext context) {}
    @Override public void onMouseDragged(MouseEvent e, Layer layer, ToolContext context) {}
}