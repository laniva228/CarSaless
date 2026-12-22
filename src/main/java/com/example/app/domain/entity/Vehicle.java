package com.example.app.domain.entity;

import java.math.BigDecimal;

/** Абстракция и инкапсуляция: общая часть всех автомобилей. */
public abstract class Vehicle {
  private final int id;
  private final String brand, model;
  private final int year;
  private final BigDecimal price;
  private final Engine engine; // композиция: двигатель создаётся вместе с машиной
  private final boolean sold;

  protected Vehicle(
      int id, String brand, String model, int year, BigDecimal price, int hp, boolean sold) {
    if (brand == null || brand.isBlank() || model == null || model.isBlank())
      throw new IllegalArgumentException("Укажите марку и модель");
    if (year < 1900 || year > java.time.Year.now().getValue() + 1)
      throw new IllegalArgumentException("Неверный год выпуска");
    if (price == null || price.signum() <= 0)
      throw new IllegalArgumentException("Цена должна быть больше 0");
    this.id = id;
    this.brand = brand.trim();
    this.model = model.trim();
    this.year = year;
    this.price = price;
    this.engine = new Engine(hp);
    this.sold = sold;
  }

  public abstract String getType(); // полиморфизм

  public int getId() {
    return id;
  }

  public String getBrand() {
    return brand;
  }

  public String getModel() {
    return model;
  }

  public int getYear() {
    return year;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public Engine getEngine() {
    return engine;
  }

  public boolean isSold() {
    return sold;
  }
}
