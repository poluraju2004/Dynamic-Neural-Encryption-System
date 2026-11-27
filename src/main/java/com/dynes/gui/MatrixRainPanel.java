package com.dynes.gui;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

/** Animated Matrix rain with a moving neon scanner line. */
public class MatrixRainPanel extends JPanel {
    private static final int FONT_SIZE = 16;
    private static final int SPEED = 45;
    private final Random random = new Random();
    private int[] drops;
    private int scanY = 0;
    private int scanDirection = 1;
    private final Timer animationTimer;

    public MatrixRainPanel() {
        setBackground(Color.BLACK);
        setOpaque(true);
        animationTimer = new Timer(SPEED, e -> {
            updateDrops();
            updateScanner();
            repaint();
        });
        animationTimer.start();
    }

    private void initializeDrops() {
        int columns = Math.max(1, getWidth() / FONT_SIZE);
        drops = new int[columns];
        for (int i = 0; i < drops.length; i++) {
            drops[i] = random.nextInt(Math.max(1, getHeight() / FONT_SIZE));
        }
    }

    private void updateDrops() {
        if (getWidth() <= 0 || getHeight() <= 0) return;
        int columns = Math.max(1, getWidth() / FONT_SIZE);
        if (drops == null || drops.length != columns) {
            initializeDrops();
            return;
        }
        for (int i = 0; i < drops.length; i++) {
            if (random.nextInt(100) > 97) drops[i] = 0;
            else drops[i]++;
            if (drops[i] * FONT_SIZE > getHeight()) drops[i] = 0;
        }
    }

    private void updateScanner() {
        scanY += scanDirection * 3;
        if (scanY >= getHeight() - 2) {
            scanY = Math.max(0, getHeight() - 2);
            scanDirection = -1;
        } else if (scanY <= 0) {
            scanY = 0;
            scanDirection = 1;
        }
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, FONT_SIZE));
        if (drops == null) initializeDrops();

        String characters = "01ABCDEFGHIJKLMNOPQRSTUVWXYZ#$%&";
        for (int i = 0; i < drops.length; i++) {
            String character = String.valueOf(characters.charAt(random.nextInt(characters.length())));
            int x = i * FONT_SIZE, y = drops[i] * FONT_SIZE;
            g.setColor(new Color(0, 180, 45, 180));
            g.drawString(character, x, y);
            g.setColor(new Color(150, 255, 170, 220));
            g.drawString(character, x, y - FONT_SIZE);
        }

        g.setPaint(new GradientPaint(0, scanY - 18, new Color(0, 255, 65, 0),
                0, scanY + 2, new Color(0, 255, 65, 45)));
        g.fillRect(0, scanY - 18, getWidth(), 22);
        g.setColor(new Color(90, 255, 130, 190));
        g.setStroke(new BasicStroke(1.4f));
        g.drawLine(0, scanY, getWidth(), scanY);
        g.dispose();
    }

    public void stopAnimation() { animationTimer.stop(); }
    public void startAnimation() { animationTimer.start(); }

    @Override public void removeNotify() {
        animationTimer.stop();
        super.removeNotify();
    }
}
