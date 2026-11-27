package com.dynes.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Neon button with a smooth hover glow, matching the DyNES terminal theme. */
public class NeonButton extends JButton {
    private final Color accent;
    private float glow = 0.0f;
    private float targetGlow = 0.0f;
    private final Timer animation;

    public NeonButton(String text, Color accent) {
        super(text);
        this.accent = accent;
        setFont(new Font("Consolas", Font.BOLD, 12));
        setForeground(accent);
        setBackground(Color.BLACK);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(10, 12, 10, 12));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (isEnabled()) targetGlow = 1.0f;
            }
            @Override public void mouseExited(MouseEvent e) {
                targetGlow = 0.0f;
            }
        });

        animation = new Timer(16, e -> {
            glow += (targetGlow - glow) * 0.22f;
            if (Math.abs(targetGlow - glow) < 0.015f) glow = targetGlow;
            repaint();
        });
        animation.start();
    }

    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(), arc = 12;

        if (glow > 0.01f && isEnabled()) {
            for (int i = 5; i >= 1; i--) {
                int alpha = Math.min(70, Math.round(glow * (12 + i * 9)));
                g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), alpha));
                g.setStroke(new BasicStroke(i * 1.3f));
                g.drawRoundRect(3 + (5 - i), 3 + (5 - i),
                        w - 7 - 2 * (5 - i), h - 7 - 2 * (5 - i), arc, arc);
            }
        }

        int fillAlpha = Math.round(18 + glow * 35);
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), fillAlpha));
        g.fillRoundRect(3, 3, w - 6, h - 6, arc, arc);
        g.setStroke(new BasicStroke(1.2f + glow * 1.2f));
        g.setColor(isEnabled() ? accent : new Color(70, 90, 70));
        g.drawRoundRect(3, 3, w - 7, h - 7, arc, arc);
        g.dispose();
        super.paintComponent(graphics);
    }

    @Override public void removeNotify() {
        animation.stop();
        super.removeNotify();
    }
}
