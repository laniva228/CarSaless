package com.example.app.presentation.controller;

import com.example.app.application.dto.*;
import com.example.app.application.usecase.CarUseCase;
import java.math.BigDecimal;
import java.util.List;

public class CarController {
  private final CarUseCase useCase;

  public CarController(CarUseCase useCase) {
    this.useCase = useCase;
  }

  public List<CarDto> search(String text) {
    return useCase.search(text);
  }

  public void delete(CarDto car) {
    useCase.delete(car);
  }

  public void sell(CarDto car, String buyer) {
    useCase.sell(car, buyer);
  }

  public void cancelSale(SaleDto sale) {
    useCase.cancelSale(sale);
  }

  public List<SaleDto> salesHistory() {
    return useCase.salesHistory();
  }

  public void save(
      int id,
      boolean sold,
      String type,
      String brand,
      String model,
      String year,
      String price,
      String hp) {
    try {
      useCase.save(
          new CarDto(
              id,
              type,
              brand,
              model,
              Integer.parseInt(year.trim()),
              new BigDecimal(price.trim().replace(" ", "").replace(" ", "").replace(',', '.')),
              Integer.parseInt(hp.trim()),
              sold));
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Год, цена и мощность должны быть числами");
    }
  }

  public BigDecimal revenue(List<SaleDto> sales) {
    return useCase.revenue(sales);
  }
}
