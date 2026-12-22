package com.example.app.presentation.ui;

import com.example.app.presentation.controller.CarController;
import javax.swing.*;

public class MainFrame extends JFrame {
  public MainFrame(CarController controller) {
    super("AutoCity  /  Автосалон");
    setDefaultCloseOperation(EXIT_ON_CLOSE);
    Dashboard page = new Dashboard(controller);
    setContentPane(page);
    setSize(1150, 740);
    setMinimumSize(new java.awt.Dimension(820, 550));
    setLocationRelativeTo(null);
    SwingUtilities.invokeLater(page::refresh);
  }
}
