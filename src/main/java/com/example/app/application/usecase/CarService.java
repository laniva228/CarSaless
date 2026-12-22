package com.example.app.application.usecase;

import com.example.app.application.dto.*;
import com.example.app.domain.entity.*;
import com.example.app.domain.repository.CarRepository;
import java.util.List;

public class CarService implements CarUseCase {
  private final CarRepository repository; // зависимость от интерфейса (DIP)

  public CarService(CarRepository repository) {
    this.repository = repository;
  }

  @Override
  public List<CarDto> search(String text) {
    String q = text.trim().toLowerCase();
    return repository.findAll().stream()
        .filter(v -> (v.getBrand() + " " + v.getModel()).toLowerCase().contains(q))
        .map(this::dto)
        .toList();
  }

  @Override
  public void save(CarDto c) {
    if (c.sold()) throw new IllegalStateException("Сначала отмените продажу");
    if (c.brand().trim().length() > 50 || c.model().trim().length() > 50)
      throw new IllegalArgumentException("Марка и модель — до 50 символов каждая");
    if (c.price().scale() > 2 || c.price().compareTo(new java.math.BigDecimal("9999999999.99")) > 0)
      throw new IllegalArgumentException(
          "Цена до 9 999 999 999,99 ₸, максимум два знака после запятой");
    Vehicle v =
        VehicleFactory.create(
            c.type(), c.id(), c.brand(), c.model(), c.year(), c.price(), c.horsePower(), c.sold());
    if (c.id() == 0) repository.add(v);
    else repository.update(v);
  }

  @Override
  public void delete(CarDto c) {
    if (c.sold()) throw new IllegalStateException("Проданный автомобиль удалить нельзя");
    repository.delete(c.id());
  }

  @Override
  public void sell(CarDto c, String buyer) {
    if (c.sold()) throw new IllegalStateException("Автомобиль продан");
    if (buyer.trim().length() > 100)
      throw new IllegalArgumentException("Имя покупателя — до 100 символов");
    if (buyer.isBlank()) throw new IllegalArgumentException("Укажите покупателя");
    repository.sell(c.id(), c.price(), buyer.trim());
  }

  @Override
  public void cancelSale(SaleDto sale) {
    repository.cancelSale(sale.id(), sale.car().id());
  }

  @Override
  public List<SaleDto> salesHistory() {
    return repository.findSales().stream()
        .map(s -> new SaleDto(s.id(), dto(s.vehicle()), s.buyer(), s.date()))
        .toList();
  }

  private CarDto dto(Vehicle v) {
    return new CarDto(
        v.getId(),
        v.getType(),
        v.getBrand(),
        v.getModel(),
        v.getYear(),
        v.getPrice(),
        v.getEngine().horsePower(),
        v.isSold());
  }

  @Override
  public java.math.BigDecimal revenue(List<SaleDto> sales) {
    return sales.stream()
        .map(s -> s.car().price())
        .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
  }
}
