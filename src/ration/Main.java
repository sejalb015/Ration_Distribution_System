package ration;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Use system look and feel for native feel
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(LoginFrame::new);
    }
}