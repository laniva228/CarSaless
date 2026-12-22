package com.example.app.application.usecase;

import com.example.app.application.dto.*;
import java.util.List;

public interface CarUseCase {
  List<CarDto> search(String text);

  void save(CarDto car);

  void delete(CarDto car);

  void sell(CarDto car, String buyer);

  void cancelSale(SaleDto sale);

  List<SaleDto> salesHistory();

  java.math.BigDecimal revenue(List<SaleDto> sales);
}
