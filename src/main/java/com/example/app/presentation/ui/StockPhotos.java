package com.example.app.presentation.ui;

import com.example.app.application.dto.CarDto;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.imageio.*;

// Один раз декодируем миниатюры из ресурсов до открытия окна.
public final class StockPhotos {
  private static final Map<String, BufferedImage> images = new HashMap<>();

  private StockPhotos() {}

  public static void preload() {
    read("toyota camry", "camry");
    read("hyundai tucson", "tucson");
    read("kamaz 5490", "kamaz");
  }

  private static void read(String model, String filename) {
    try (var in = StockPhotos.class.getResourceAsStream("/images/" + filename + ".jpg")) {
      if (in == null) return;
      try (var data = ImageIO.createImageInputStream(in)) {
        var reader = ImageIO.getImageReadersByFormatName("jpeg").next();
        try {
          reader.setInput(data);
          var param = reader.getDefaultReadParam();
          int step = Math.max(1, reader.getWidth(0) / 960);
          param.setSourceSubsampling(step, step, 0, 0);
          images.put(model, reader.read(0, param));
        } finally {
          reader.dispose();
        }
      }
    } catch (java.io.IOException ex) {
      System.err.println("Фото недоступно: " + filename);
    }
  }

  static BufferedImage find(CarDto car) {
    return images.get(
        (car.brand() + " " + car.model()).toLowerCase(Locale.ROOT).replace("камаз", "kamaz"));
  }
}
