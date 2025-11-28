package com.graphiceditor.canvas;

import com.graphiceditor.soa.ImageCreationService;
import com.graphiceditor.soa.ImageSaveService;
import com.graphiceditor.tools.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class CanvasPanel extends JPanel implements ToolContext {

    private List<Layer> layers;
    private int currentLayerIndex;
    private Tool currentTool;

    private Color currentColor = Color.BLACK;
    private int currentStrokeWidth = 1;
    public boolean fillShape = false;

    private boolean isBlackAndWhiteMode = false;
    private boolean isInfraredMode = false;

    private ImageCreationService imageService;


    public CanvasPanel() {
        layers = new ArrayList<>();
        currentLayerIndex = 0;
        imageService = new ImageCreationService();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        layers.add(new Layer(screenSize.width, screenSize.height));
        setPreferredSize(screenSize);

        this.currentTool = new ShapeTool("Line");

        setFocusable(true);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                getCurrentLayer().ifPresent(layer ->
                        currentTool.onMousePressed(e, layer, CanvasPanel.this)
                );
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                getCurrentLayer().ifPresent(layer ->
                        currentTool.onMouseReleased(e, layer, CanvasPanel.this)
                );
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                getCurrentLayer().ifPresent(layer ->
                        currentTool.onMouseDragged(e, layer, CanvasPanel.this)
                );
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                getCurrentLayer().ifPresent(layer ->
                        currentTool.onKeyTyped(e, layer, CanvasPanel.this)
                );
            }
        });
    }

    @Override
    public Color getColor() {
        return currentColor;
    }

    @Override
    public int getStrokeWidth() {
        return currentStrokeWidth;
    }

    @Override
    public boolean isFill() {
        return fillShape;
    }

    @Override
    public void repaint() {
        super.repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (Layer layer : layers) {
            g.drawImage(layer.getImage(), 0, 0, this);
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(currentColor);
        g2.setStroke(new BasicStroke(currentStrokeWidth));
        currentTool.drawPreview(g2, this);

        g2.dispose();
    }

    public void startDrawingLine() {
        this.currentTool = new ShapeTool("Line");
    }

    public void startDrawingRectangle() {
        this.currentTool = new ShapeTool("Rectangle");
    }

    public void startDrawingCircle() {
        this.currentTool = new ShapeTool("Circle");
    }

    public void startEraser() {
        this.currentTool = new EraserTool();
    }

    public void startDrawingText() {
        this.currentTool = new TextTool();
        requestFocusInWindow();
    }

    public void toggleBlackAndWhiteMode() {
        isBlackAndWhiteMode = !isBlackAndWhiteMode;
        if (isBlackAndWhiteMode) isInfraredMode = false;
        updateLayerEffects();
        repaint();
    }

    public void toggleInfraredMode() {
        isInfraredMode = !isInfraredMode;
        if (isInfraredMode) isBlackAndWhiteMode = false;
        updateLayerEffects();
        repaint();
    }

    private void updateLayerEffects() {
        getCurrentLayer().ifPresent(layer -> {
            layer.setBlackAndWhiteMode(isBlackAndWhiteMode);
            layer.setInfraredMode(isInfraredMode);
        });
    }

    public boolean isBlackAndWhiteMode() { return isBlackAndWhiteMode; }
    public boolean isInfraredMode() { return isInfraredMode; }

    public void saveImage(String path, String format) {
        int w = getWidth();
        int h = getHeight();
        int imageType = "png".equalsIgnoreCase(format) ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;

        BufferedImage finalImage = new BufferedImage(w, h, imageType);
        Graphics2D g2 = finalImage.createGraphics();

        if (!"png".equalsIgnoreCase(format)) {
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, w, h);
        }

        for (Layer layer : layers) {
            g2.drawImage(layer.getImage(), 0, 0, null);
        }
        g2.dispose();

        new ImageSaveService().saveImage(finalImage, format, path);
    }

    public void createNewImage(int width, int height) {
        layers.clear();
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        layers.add(new Layer(screenSize.width, screenSize.height));
        currentLayerIndex = 0;
        isBlackAndWhiteMode = false;
        isInfraredMode = false;
        repaint();
    }

    public void loadImage(String path) {
        BufferedImage loadedImage = imageService.loadImage(path);
        if (loadedImage != null) {
            Layer newLayer = new Layer(loadedImage.getWidth(), loadedImage.getHeight());
            newLayer.drawImage(loadedImage, 0, 0);
            layers.add(newLayer);
            currentLayerIndex = layers.size() - 1;
            repaint();
        }
    }

    public void addLayer() {
        Layer newLayer = new Layer(getWidth(), getHeight());
        newLayer.setBlackAndWhiteMode(isBlackAndWhiteMode);
        newLayer.setInfraredMode(isInfraredMode);
        layers.add(newLayer);
        currentLayerIndex = layers.size() - 1;
        repaint();
    }

    public void removeLayer() {
        if (layers.size() > 1) {
            layers.remove(currentLayerIndex);
            currentLayerIndex = Math.max(0, currentLayerIndex - 1);
            repaint();
        }
    }

    public void switchLayer(int layerIndex) {
        if (layerIndex >= 0 && layerIndex < layers.size()) {
            currentLayerIndex = layerIndex;
            repaint();
        }
    }

    private java.util.Optional<Layer> getCurrentLayer() {
        if (layers.isEmpty() || currentLayerIndex < 0 || currentLayerIndex >= layers.size()) {
            return java.util.Optional.empty();
        }
        return java.util.Optional.of(layers.get(currentLayerIndex));
    }

    public void setCurrentColor(Color colorCode) { this.currentColor = colorCode; }
    public void setFillShape(boolean fill) { this.fillShape = fill; }
    public void setStrokeWidth(int width) { this.currentStrokeWidth = width; }



}