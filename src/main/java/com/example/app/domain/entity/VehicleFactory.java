package com.example.app.domain.entity;

import java.math.BigDecimal;

/** Паттерн Factory. */
public final class VehicleFactory {
  private VehicleFactory() {}

  public static Vehicle create(
      String type,
      int id,
      String brand,
      String model,
      int year,
      BigDecimal price,
      int hp,
      boolean sold) {
    return switch (type) {
      case PassengerCar.TYPE -> new PassengerCar(id, brand, model, year, price, hp, sold);
      case Truck.TYPE -> new Truck(id, brand, model, year, price, hp, sold);
      default -> throw new IllegalArgumentException("Неизвестный тип: " + type);
    };
  }
}
