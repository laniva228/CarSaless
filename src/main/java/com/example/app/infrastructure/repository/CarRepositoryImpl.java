package com.example.app.infrastructure.repository;

import com.example.app.domain.entity.*;
import com.example.app.domain.repository.CarRepository;
import com.example.app.infrastructure.datasource.DatabaseConfig;
import java.sql.*;
import java.util.*;

public class CarRepositoryImpl implements CarRepository {
  private final DatabaseConfig db;

  public CarRepositoryImpl(DatabaseConfig db) {
    this.db = db;
  }

  @Override
  public List<Vehicle> findAll() {
    try (Connection c = db.getConnection();
        PreparedStatement s = c.prepareStatement("SELECT * FROM cars ORDER BY id");
        ResultSet r = s.executeQuery()) {
      List<Vehicle> list = new ArrayList<>();
      while (r.next()) list.add(map(r));
      return list;
    } catch (SQLException e) {
      throw error(e);
    }
  }

  @Override
  public void add(Vehicle v) {
    execute(
        "INSERT INTO cars(type,brand,model,year,price,horse_power) VALUES(?,?,?,?,?,?)",
        v.getType(),
        v.getBrand(),
        v.getModel(),
        v.getYear(),
        v.getPrice(),
        v.getEngine().horsePower());
  }

  @Override
  public void update(Vehicle v) {
    execute(
        "UPDATE cars SET type=?,brand=?,model=?,year=?,price=?,horse_power=? WHERE id=? AND"
            + " sold=FALSE",
        v.getType(),
        v.getBrand(),
        v.getModel(),
        v.getYear(),
        v.getPrice(),
        v.getEngine().horsePower(),
        v.getId());
  }

  @Override
  public void delete(int id) {
    execute("DELETE FROM cars WHERE id=? AND sold=FALSE", id);
  }

  @Override
  public void sell(int id, java.math.BigDecimal price, String buyer) {
    try (Connection c = db.getConnection()) {
      c.setAutoCommit(false); // транзакция; при закрытии без commit будет откат
      try (PreparedStatement u =
              c.prepareStatement(
                  "UPDATE cars SET sold=TRUE WHERE id=? AND sold=FALSE AND price=?");
          PreparedStatement i = c.prepareStatement("INSERT INTO sales(car_id,buyer) VALUES(?,?)")) {
        u.setInt(1, id);
        u.setBigDecimal(2, price);
        if (u.executeUpdate() == 0)
          throw new IllegalStateException("Цена или статус изменились. Обновите каталог.");
        i.setInt(1, id);
        i.setString(2, buyer);
        i.executeUpdate();
        c.commit();
      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    } catch (SQLException e) {
      throw error(e);
    }
  }

  @Override
  public List<Sale> findSales() {
    String sql =
        "SELECT s.id AS sale_id,c.*, s.buyer, s.sale_date FROM sales s JOIN cars c ON c.id=s.car_id"
            + " ORDER BY s.id DESC";
    try (Connection c = db.getConnection();
        PreparedStatement s = c.prepareStatement(sql);
        ResultSet r = s.executeQuery()) {
      List<Sale> list = new ArrayList<>();
      while (r.next())
        list.add(
            new Sale(
                r.getInt("sale_id"),
                map(r),
                r.getString("buyer"),
                r.getTimestamp("sale_date").toLocalDateTime()));
      return list;
    } catch (SQLException e) {
      throw error(e);
    }
  }

  @Override
  public void cancelSale(int saleId, int carId) {
    try (Connection c = db.getConnection()) {
      c.setAutoCommit(false);
      try (PreparedStatement car =
              c.prepareStatement("UPDATE cars SET sold=FALSE WHERE id=? AND sold=TRUE");
          PreparedStatement sale =
              c.prepareStatement("DELETE FROM sales WHERE id=? AND car_id=?")) {
        car.setInt(1, carId);
        sale.setInt(1, saleId);
        sale.setInt(2, carId);
        if (car.executeUpdate() != 1 || sale.executeUpdate() != 1)
          throw new IllegalStateException("Продажа изменилась. Обновите список.");
        c.commit();
      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    } catch (SQLException e) {
      throw error(e);
    }
  }

  private Vehicle map(ResultSet r) throws SQLException {
    return VehicleFactory.create(
        r.getString("type"),
        r.getInt("id"),
        r.getString("brand"),
        r.getString("model"),
        r.getInt("year"),
        r.getBigDecimal("price"),
        r.getInt("horse_power"),
        r.getBoolean("sold"));
  }

  private void execute(String sql, Object... args) {
    try (Connection c = db.getConnection();
        PreparedStatement s = c.prepareStatement(sql)) {
      for (int i = 0; i < args.length; i++) s.setObject(i + 1, args[i]);
      if (s.executeUpdate() != 1)
        throw new IllegalStateException("Запись изменилась. Обновите каталог.");
    } catch (SQLException e) {
      throw error(e);
    }
  }

  private RuntimeException error(SQLException e) {
    return new IllegalStateException("Ошибка базы данных: " + e.getMessage(), e);
  }
}
