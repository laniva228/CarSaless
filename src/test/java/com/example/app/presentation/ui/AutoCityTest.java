package com.example.app.presentation.ui;

import static org.junit.jupiter.api.Assertions.*;

import com.example.app.application.dto.*;
import com.example.app.application.usecase.CarService;
import com.example.app.infrastructure.datasource.DatabaseConfig;
import com.example.app.infrastructure.repository.CarRepositoryImpl;
import com.example.app.presentation.controller.CarController;
import java.nio.file.*;
import java.sql.*;
import java.util.UUID;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.*;

class AutoCityTest {
  private CarController app;

  @BeforeEach
  void setup() throws Exception {
    // База изолирована от рабочего MySQL даже при наличии пароля.
    String url =
        "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1;NON_KEYWORDS=YEAR";
    DatabaseConfig local =
        new DatabaseConfig() {
          @Override
          public Connection getConnection() throws SQLException {
            return DriverManager.getConnection(url);
          }
        };
    try (var db = local.getConnection();
        var st = db.createStatement()) {
      for (String sql : Files.readString(Path.of("schema.sql")).split(";")) {
        if (sql.trim().matches("(?s)^(CREATE TABLE|INSERT).*")) st.execute(sql);
      }
    }
    app = new CarController(new CarService(new CarRepositoryImpl(local)));
  }

  @Test
  void crud() {
    app.save(0, false, "Легковой", "Ford", "Focus", "2021", "5 000 000", "155");
    CarDto car = app.search("ford").get(0);
    app.save(car.id(), false, "Легковой", "Ford", "Focus", "2021", "6000000", "155");
    assertEquals(6000000, app.search("focus").get(0).price().intValueExact());
    assertThrows(IllegalStateException.class, () -> app.sell(car, "Тест"));
    app.delete(car);
    assertEquals(3, app.search("").size());
  }

  @Test
  void invalidInput() {
    assertThrows(
        IllegalArgumentException.class,
        () -> app.save(0, false, "Легковой", "A", "B", "2021", "0", "90"));
    assertThrows(IllegalArgumentException.class, () -> app.sell(app.search("camry").get(0), " "));
    assertTrue(app.salesHistory().isEmpty());
  }

  @Test
  void saleAndReturn() {
    CarDto c = app.search("camry").get(0);
    app.sell(c, "Тест");
    assertEquals(16500000, app.revenue(app.salesHistory()).intValueExact());
    assertThrows(IllegalStateException.class, () -> app.sell(c, "Другой"));
    assertThrows(IllegalStateException.class, () -> app.delete(c));
    app.cancelSale(app.salesHistory().get(0));
    assertFalse(app.search("camry").get(0).sold());
    assertTrue(app.salesHistory().isEmpty());
  }

  @Test
  void rollback() {
    CarDto c = app.search("5490").get(0);
    app.sell(c, "Тест");
    SaleDto s = app.salesHistory().get(0);
    assertThrows(
        IllegalStateException.class,
        () -> app.cancelSale(new SaleDto(-1, s.car(), s.buyer(), s.date())));
    assertTrue(app.search("5490").get(0).sold());
    assertEquals(1, app.salesHistory().size());
  }

  @Test
  void pictures() {
    StockPhotos.preload();
    assertEquals(3, app.search("").stream().filter(c -> StockPhotos.find(c) != null).count());
  }

  @Test
  void history() {
    app.sell(app.search("tucson").get(0), "Учебный покупатель");
    SaleDto sale = app.salesHistory().get(0);
    assertEquals("Учебный покупатель", sale.buyer());
    assertEquals("Tucson", sale.car().model());
    assertNotNull(sale.date());
  }

  @Test
  void filters() throws Exception {
    var list = app.search("");
    SwingUtilities.invokeAndWait(
        () -> {
          Dashboard p = new Dashboard(app);
          p.cars = list;
          p.build();
          p.search.setText("camry");
          assertEquals(1, p.visible.size());
          p.reset();
          p.type.setSelectedIndex(2);
          assertEquals(1, p.visible.size());
          assertEquals("Грузовой", p.visible.get(0).type());
          p.reset();
          assertEquals(3, p.visible.size());
        });
  }

  @Test
  void backgroundLoad() throws Exception {
    Dashboard[] panel = new Dashboard[1];
    SwingUtilities.invokeAndWait(
        () -> {
          panel[0] = new Dashboard(app);
          panel[0].refresh();
          assertTrue(panel[0].busy);
        });
    for (int i = 0; i < 100; i++) {
      Thread.sleep(40);
      boolean[] busy = {true};
      SwingUtilities.invokeAndWait(() -> busy[0] = panel[0].busy);
      if (!busy[0]) break;
    }
    SwingUtilities.invokeAndWait(
        () -> {
          assertFalse(panel[0].busy);
          assertEquals(3, panel[0].visible.size());
        });
  }
}
