package com.example.app.domain.repository;

import com.example.app.domain.entity.*;
import java.util.List;

public interface CarRepository {
  List<Vehicle> findAll();

  void add(Vehicle v);

  void update(Vehicle v);

  void delete(int id);

  void sell(int id, java.math.BigDecimal price, String buyer);

  void cancelSale(int saleId, int carId);

  List<Sale> findSales();
}
