package com.graphiceditor.decorator;

import java.awt.image.BufferedImage;

public class InfraredEffect implements ImageEffect {
    @Override
    public BufferedImage applyEffect(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);

                int alpha = (rgb >> 24) & 0xFF;

                int red = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue = rgb & 0xFF;

                int brightness = (int)(red * 0.3 + green * 0.59 + blue * 0.11);

                int newRed = Math.min((int)(brightness * 1.4), 255);

                int newGreen = Math.max((int)(green * 0.2), 0);
                int newBlue = Math.max((int)(blue * 0.2), 0);

                int newPixel = (alpha << 24) | (newRed << 16) | (newGreen << 8) | newBlue;

                image.setRGB(x, y, newPixel);
            }
        }
        return image;
    }
}