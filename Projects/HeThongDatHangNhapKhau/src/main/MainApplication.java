package main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class MainApplication {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            usecase_phanbo.view.PhanBoView dashboard = new usecase_phanbo.view.PhanBoView();
            dashboard.setVisible(true);
        });
    }
}
