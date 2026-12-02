package com.example.restroom.main;

import com.example.restroom.view.RestroomFrame;
import com.formdev.flatlaf.FlatIntelliJLaf; // Modern Light Theme (혹은 FlatDarkLaf 로 변경 가능)
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            // Modern FlatLaf UI 적용
            UIManager.setLookAndFeel(new FlatIntelliJLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        // Swing GUI 실행
        SwingUtilities.invokeLater(() -> {
            RestroomFrame frame = new RestroomFrame();
            frame.setVisible(true);
        });
    }
}