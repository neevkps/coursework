package com.graphiceditor.toolbar;

import com.graphiceditor.canvas.CanvasPanel;
import com.graphiceditor.ColorPanel.ColorFactory;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ToolBar extends JPanel {
    private CanvasPanel canvasPanel;
    private String selectedColorCode = "#000000";

    private final Color MAIN_COLOR = new Color(8, 42, 66);
    private final Color HOVER_COLOR = new Color(0, 86, 140);
    private final Color TEXT_COLOR = Color.WHITE;

    private final Color TOGGLE_ON_COLOR = new Color(2, 145, 63);
    private final Color TOGGLE_OFF_COLOR = new Color(149, 165, 166);

    private List<JButton> toolButtons = new ArrayList<>();

    public ToolBar(CanvasPanel canvasPanel) {
        this.canvasPanel = canvasPanel;

        setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        setBackground(new Color(236, 240, 241));
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        add(createStyledButton("New 📄", e -> canvasPanel.createNewImage(800, 600)));

        add(createStyledButton("Load 📂", e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter("Image Files", "jpg", "png", "bmp"));
            int result = fileChooser.showOpenDialog(null);
            if (result == JFileChooser.APPROVE_OPTION) {
                canvasPanel.loadImage(fileChooser.getSelectedFile().getAbsolutePath());
            }
        }));

        add(createStyledButton("Save 💾", e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Image");
            FileNameExtensionFilter pngFilter = new FileNameExtensionFilter("PNG Image (*.png)", "png");
            FileNameExtensionFilter jpgFilter = new FileNameExtensionFilter("JPEG Image (*.jpg)", "jpg", "jpeg");
            FileNameExtensionFilter bmpFilter = new FileNameExtensionFilter("Bitmap Image (*.bmp)", "bmp");

            fileChooser.addChoosableFileFilter(pngFilter);
            fileChooser.addChoosableFileFilter(jpgFilter);
            fileChooser.addChoosableFileFilter(bmpFilter);
            fileChooser.setFileFilter(pngFilter);

            int result = fileChooser.showSaveDialog(null);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                String path = file.getAbsolutePath();
                String format = "png";

                if (path.toLowerCase().endsWith(".jpg") || path.toLowerCase().endsWith(".jpeg")) format = "jpg";
                else if (path.toLowerCase().endsWith(".bmp")) format = "bmp";
                else if (path.toLowerCase().endsWith(".png")) format = "png";
                else {
                    javax.swing.filechooser.FileFilter selectedFilter = fileChooser.getFileFilter();
                    if (selectedFilter == jpgFilter) { format = "jpg"; path += ".jpg"; }
                    else if (selectedFilter == bmpFilter) { format = "bmp"; path += ".bmp"; }
                    else { format = "png"; path += ".png"; }
                }
                canvasPanel.saveImage(path, format);
                JOptionPane.showMessageDialog(null, "Image saved as " + format.toUpperCase() + " successfully!");
            }
        }));

        add(createSeparator());

        JButton eraserBtn = createStyledButton("Eraser \uD83E\uDDF9", null);
        JButton rectBtn = createStyledButton("Rect \u2B1C", null);
        JButton circleBtn = createStyledButton("Circle \u26AA", null);
        JButton lineBtn = createStyledButton("Line \uD83D\uDCCF", null);
        JButton textBtn = createStyledButton("Text \uD83D\uDCDD", null);

        toolButtons.add(eraserBtn);
        toolButtons.add(rectBtn);
        toolButtons.add(circleBtn);
        toolButtons.add(lineBtn);
        toolButtons.add(textBtn);

        eraserBtn.addActionListener(e -> { canvasPanel.startEraser(); activateToolButton(eraserBtn); });
        add(eraserBtn);

        rectBtn.addActionListener(e -> { canvasPanel.startDrawingRectangle(); activateToolButton(rectBtn); });
        add(rectBtn);

        circleBtn.addActionListener(e -> { canvasPanel.startDrawingCircle(); activateToolButton(circleBtn); });
        add(circleBtn);

        lineBtn.addActionListener(e -> { canvasPanel.startDrawingLine(); activateToolButton(lineBtn); });
        add(lineBtn);
        textBtn.addActionListener(e -> {
            canvasPanel.startDrawingText();
            activateToolButton(textBtn);
        });
        add(textBtn);

        activateToolButton(lineBtn);

        add(createSeparator());

        add(createStyledButton("Width", e -> {
            String[] options = {"Thin (1px)", "Medium (5px)", "Thick (10px)"};
            int choice = JOptionPane.showOptionDialog(null, "Thickness", "Settings",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice == 0) canvasPanel.setStrokeWidth(1);
            else if (choice == 1) canvasPanel.setStrokeWidth(5);
            else if (choice == 2) canvasPanel.setStrokeWidth(10);
        }));

        JButton colorBtn = createStyledButton("Color", null);
        colorBtn.setBackground(Color.BLACK);
        colorBtn.addActionListener(e -> {
            Color c = JColorChooser.showDialog(null, "Select Color", Color.decode(selectedColorCode));
            if (c != null) {
                selectedColorCode = String.format("#%06x", c.getRGB() & 0xFFFFFF);
                canvasPanel.setCurrentColor(ColorFactory.getColor(selectedColorCode));
                colorBtn.setBackground(c);
                colorBtn.setForeground(isColorDark(c) ? Color.WHITE : Color.BLACK);
            }
        });
        add(colorBtn);

        JButton fillButton = createStyledButton("Fill: OFF", null);
        fillButton.setBackground(TOGGLE_OFF_COLOR);
        fillButton.addActionListener(e -> {
            canvasPanel.setFillShape(!canvasPanel.fillShape);
            boolean isOn = canvasPanel.fillShape;
            fillButton.setText(isOn ? "Fill: ON" : "Fill: OFF");
            fillButton.setBackground(isOn ? TOGGLE_ON_COLOR : TOGGLE_OFF_COLOR);
        });
        add(fillButton);

        add(createSeparator());

        add(createStyledButton("+ Layer", e -> canvasPanel.addLayer()));
        add(createStyledButton("- Layer", e -> canvasPanel.removeLayer()));
        add(createStyledButton("Switch L", e -> {
            String res = JOptionPane.showInputDialog("Layer index:");
            if(res != null) {
                try { canvasPanel.switchLayer(Integer.parseInt(res)); } catch(Exception ex){}
            }
        }));

        add(createSeparator());

        JButton bwButton = createStyledButton("B&W: OFF", null);
        JButton infraButton = createStyledButton("Infra: OFF", null);
        bwButton.setBackground(TOGGLE_OFF_COLOR);
        infraButton.setBackground(TOGGLE_OFF_COLOR);

        bwButton.addActionListener(e -> {
            canvasPanel.toggleBlackAndWhiteMode();
            updateEffectButtons(bwButton, infraButton);
        });
        add(bwButton);

        infraButton.addActionListener(e -> {
            canvasPanel.toggleInfraredMode();
            updateEffectButtons(bwButton, infraButton);
        });
        add(infraButton);
    }

    private void activateToolButton(JButton activeBtn) {
        for (JButton btn : toolButtons) {
            if (btn == activeBtn) btn.setBackground(TOGGLE_ON_COLOR);
            else btn.setBackground(MAIN_COLOR);
        }
    }

    private void updateEffectButtons(JButton bwBtn, JButton infraBtn) {
        boolean bw = canvasPanel.isBlackAndWhiteMode();
        boolean infra = canvasPanel.isInfraredMode();
        bwBtn.setText(bw ? "B&W: ON" : "B&W: OFF");
        bwBtn.setBackground(bw ? TOGGLE_ON_COLOR : TOGGLE_OFF_COLOR);
        infraBtn.setText(infra ? "Infra: ON" : "Infra: OFF");
        infraBtn.setBackground(infra ? TOGGLE_ON_COLOR : TOGGLE_OFF_COLOR);
    }

    private JButton createStyledButton(String text, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBackground(MAIN_COLOR);
        button.setForeground(TEXT_COLOR);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        if (action != null) button.addActionListener(action);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.getBackground().equals(MAIN_COLOR)) button.setBackground(HOVER_COLOR);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (button.getBackground().equals(HOVER_COLOR)) button.setBackground(MAIN_COLOR);
            }
        });
        return button;
    }

    private JSeparator createSeparator() {
        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 24));
        sep.setForeground(Color.GRAY);
        return sep;
    }

    private boolean isColorDark(Color c) {
        return (1 - (0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue()) / 255) > 0.5;
    }
}