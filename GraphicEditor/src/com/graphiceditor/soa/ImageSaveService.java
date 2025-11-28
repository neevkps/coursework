package com.graphiceditor.soa;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class ImageSaveService {
    public void saveImage(BufferedImage image, String format, String path) {
        try {
            ImageIO.write(image, format, new File(path));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}


