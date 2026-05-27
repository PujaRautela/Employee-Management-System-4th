package main;

import ui.LoginFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            // Ensure button colors remain our custom blue/white across look-and-feels
            UIManager.put("Button.background", new javax.swing.plaf.ColorUIResource(25, 118, 210));
            UIManager.put("Button.foreground", new javax.swing.plaf.ColorUIResource(255, 255, 255));
            UIManager.put("Button.select", new javax.swing.plaf.ColorUIResource(13, 71, 161));
            UIManager.put("Button.focus", new javax.swing.plaf.ColorUIResource(21, 101, 192));
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(LoginFrame::new);
    }
}