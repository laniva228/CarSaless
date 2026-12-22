package com.example.app.domain.entity;

import java.math.BigDecimal;

public class Truck extends Vehicle {
  public static final String TYPE = "Грузовой";

  public Truck(
      int id, String brand, String model, int year, BigDecimal price, int hp, boolean sold) {
    super(id, brand, model, year, price, hp, sold);
  }

  @Override
  public String getType() {
    return TYPE;
  }
}
