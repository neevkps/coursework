package com.graphiceditor;

import com.graphiceditor.canvas.CanvasPanel;
import com.graphiceditor.toolbar.ToolBar;

import javax.swing.*;
import java.awt.*;

public class MainEditor {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Graphic Editor");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 700);
        CanvasPanel canvasPanel = new CanvasPanel();
        frame.add(canvasPanel, BorderLayout.CENTER);
        ToolBar toolBar = new ToolBar(canvasPanel);
        frame.add(toolBar, BorderLayout.NORTH);
        frame.setVisible(true);
    }
}





