package com.graphiceditor.canvas;

import com.graphiceditor.prototype.GraphicPrimitive;
import com.graphiceditor.decorator.BlackAndWhiteEffect;
import com.graphiceditor.decorator.InfraredEffect;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class Layer {
    private BufferedImage originalImage;
    private BufferedImage displayImage;

    private List<GraphicPrimitive> shapes = new ArrayList<>();
    private List<Color> colors = new ArrayList<>();
    private List<Rectangle> bounds = new ArrayList<>();
    private List<String> texts = new ArrayList<>();
    private List<Boolean> fills = new ArrayList<>();
    private List<Integer> strokeWidths = new ArrayList<>();

    private boolean isBnWActive = false;
    private boolean isInfraredActive = false;

    public Layer(int width, int height) {
        originalImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        displayImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    }

    public BufferedImage getImage() {
        return displayImage;
    }

    public void addShape(GraphicPrimitive shape, Color color, int x, int y, int width, int height, boolean filled, int strokeWidth) {
        shapes.add(shape);
        colors.add(color);
        bounds.add(new Rectangle(x, y, width, height));
        texts.add(null);
        fills.add(filled);
        strokeWidths.add(strokeWidth);
        redraw();
    }

    public void addText(String text, Color color, int x, int y) {
        shapes.add(null);
        colors.add(color);
        bounds.add(new Rectangle(x, y, 0, 0));
        texts.add(text);
        fills.add(true);
        strokeWidths.add(1);
        redraw();
    }

    public void drawImage(BufferedImage img, int x, int y) {
        Graphics2D g = originalImage.createGraphics();
        g.drawImage(img, x, y, null);
        g.dispose();
        updateDisplayImage();
    }

    private void redraw() {
        Graphics2D g = originalImage.createGraphics();

        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0, 0, originalImage.getWidth(), originalImage.getHeight());

        g.setComposite(AlphaComposite.SrcOver);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int i = 0; i < shapes.size(); i++) {
            GraphicPrimitive shape = shapes.get(i);
            Color color = colors.get(i);
            Rectangle rect = bounds.get(i);
            String text = texts.get(i);
            Boolean filled = fills.get(i);
            Integer strokeWidth = strokeWidths.get(i);

            if (text != null) {
                g.setColor(color);
                g.setFont(new Font("Arial", Font.PLAIN, 20));
                g.drawString(text, rect.x, rect.y);
            } else if (shape != null) {
                shape.draw(g, color, rect.x, rect.y, rect.width, rect.height, filled, strokeWidth);
            }
        }
        g.dispose();
        updateDisplayImage();
    }

    private void updateDisplayImage() {
        if (isBnWActive) {
            BufferedImage copy = copyImage(originalImage);
            this.displayImage = new BlackAndWhiteEffect().applyEffect(copy);
        }
        else if (isInfraredActive) {
            BufferedImage copy = copyImage(originalImage);
            this.displayImage = new InfraredEffect().applyEffect(copy);
        }
        else {

            drawContent(this.displayImage, this.originalImage);
        }
    }

    public void setBlackAndWhiteMode(boolean isActive) {
        this.isBnWActive = isActive;
        if (isActive) this.isInfraredActive = false;
        updateDisplayImage();
    }

    public void setInfraredMode(boolean isActive) {
        this.isInfraredActive = isActive;
        if (isActive) this.isBnWActive = false;
        updateDisplayImage();
    }


    public void clear() {
        shapes.clear();
        colors.clear();
        bounds.clear();
        texts.clear();
        fills.clear();
        strokeWidths.clear();
        redraw();
    }

    private void drawContent(BufferedImage dest, BufferedImage src) {
        Graphics2D g = dest.createGraphics();
        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0, 0, dest.getWidth(), dest.getHeight());
        g.setComposite(AlphaComposite.SrcOver);
        g.drawImage(src, 0, 0, null);
        g.dispose();
    }

    private BufferedImage copyImage(BufferedImage source) {
        BufferedImage b = new BufferedImage(source.getWidth(), source.getHeight(), source.getType());
        Graphics g = b.getGraphics();
        g.drawImage(source, 0, 0, null);
        g.dispose();
        return b;
    }
}