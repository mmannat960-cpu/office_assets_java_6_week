package com.assetms;

import com.assetms.ui.screens.LoginScreen;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> new LoginScreen().setVisible(true));
    }
}
