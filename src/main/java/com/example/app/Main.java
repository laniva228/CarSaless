package com.example.app;

import com.example.app.application.usecase.CarService;
import com.example.app.infrastructure.datasource.DatabaseConfig;
import com.example.app.infrastructure.repository.CarRepositoryImpl;
import com.example.app.presentation.controller.CarController;
import com.example.app.presentation.ui.MainFrame;
import javax.swing.SwingUtilities;

public class Main {
  public static void main(String[] args) {
    com.example.app.presentation.ui.StockPhotos.preload();
    SwingUtilities.invokeLater(
        () ->
            new MainFrame(
                    new CarController(new CarService(new CarRepositoryImpl(new DatabaseConfig()))))
                .setVisible(true));
  }
}
