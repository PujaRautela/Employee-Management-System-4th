package ui;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;

public class UIUtils {

    public static void stylePrimaryButton(JButton b) {
        Color base = new Color(25, 118, 210);
        Color hover = new Color(21, 101, 192);
        Color pressed = new Color(13, 71, 161);

        b.setFont(new Font("Segoe UI", Font.BOLD, 15));
        b.setBackground(base);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        b.setRolloverEnabled(true);
        // Use BasicButtonUI so background color is respected across platform
        // look-and-feels
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());

        b.getModel().addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                ButtonModel m = b.getModel();
                if (!m.isEnabled()) {
                    b.setBackground(base.darker());
                    b.setForeground(new Color(200, 200, 200));
                } else if (m.isPressed()) {
                    b.setBackground(pressed);
                } else if (m.isRollover()) {
                    b.setBackground(hover);
                } else {
                    b.setBackground(base);
                }
            }
        });
    }
}
