package com.example.app.presentation.ui;

import com.example.app.application.dto.*;
import com.example.app.presentation.controller.CarController;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

final class Dashboard extends JPanel {
  static final Color ink = Color.WHITE;
  private static final Color BACK = new Color(0x161719);
  private static final Color PANEL = new Color(0x242529);
  private static final Color MUTED = new Color(0xbdbfc6);
  private static final Color RED = new Color(0xce272d);
  private final CarController controller;

  List<CarDto> cars = List.of(), visible = List.of();
  List<SaleDto> sales = List.of();
  final JTextField search = new JTextField(20);
  final JComboBox<String> type = new JComboBox<>(new String[] {"Все типы", "Легковой", "Грузовой"});
  private final JPanel center = new JPanel(new BorderLayout(0, 16));
  private final JPanel grid = new JPanel();
  private final JScrollPane scroll = new JScrollPane(grid);
  private final JLabel info = label("", 13, MUTED, false);
  private final JButton catalogButton, salesButton;
  private boolean history;
  boolean busy;

  Dashboard(CarController controller) {
    super(new BorderLayout());
    this.controller = controller;
    setBackground(BACK);

    JPanel menu = new JPanel();
    menu.setBackground(PANEL);
    menu.setPreferredSize(new Dimension(170, 200));
    menu.setBorder(new EmptyBorder(24, 12, 18, 12));
    menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
    JLabel logo = label("<html><i>AUTO<font color='#ff433c'>CITY</font></i></html>", 25, ink, true);
    logo.setBorder(new EmptyBorder(0, 9, 30, 0));
    logo.setAlignmentX(LEFT_ALIGNMENT);
    menu.add(logo);
    catalogButton = button("Каталог", RED, () -> open(false));
    salesButton = button("Продажи", PANEL, () -> open(true));
    for (JButton b : List.of(catalogButton, salesButton)) {
      b.setAlignmentX(LEFT_ALIGNMENT);
      b.setMaximumSize(new Dimension(146, 43));
      menu.add(b);
      menu.add(Box.createVerticalStrut(8));
    }
    menu.add(Box.createVerticalGlue());
    JButton refreshButton = button("Обновить", PANEL, this::refresh);
    refreshButton.setAlignmentX(LEFT_ALIGNMENT);
    refreshButton.setMaximumSize(new Dimension(146, 43));
    menu.add(refreshButton);
    add(menu, BorderLayout.WEST);

    center.setBackground(BACK);
    center.setBorder(new EmptyBorder(24, 26, 20, 26));
    add(center, BorderLayout.CENTER);
    grid.setBackground(BACK);
    JPanel holder = new JPanel(new BorderLayout());
    holder.setBackground(BACK);
    holder.add(grid, BorderLayout.NORTH);
    scroll.setViewportView(holder);
    scroll.setBorder(null);
    scroll.getVerticalScrollBar().setUnitIncrement(20);
    scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    scroll
        .getViewport()
        .addComponentListener(
            new ComponentAdapter() {
              public void componentResized(ComponentEvent e) {
                render();
              }
            });

    search
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {
              public void insertUpdate(DocumentEvent e) {
                render();
              }

              public void removeUpdate(DocumentEvent e) {
                render();
              }

              public void changedUpdate(DocumentEvent e) {
                render();
              }
            });
    type.addActionListener(e -> render());
    build();
  }

  private void open(boolean showHistory) {
    history = showHistory;
    reset();
    build();
  }

  void reset() {
    search.setText("");
    type.setSelectedIndex(0);
  }

  void build() {
    center.removeAll();
    catalogButton.setBackground(history ? PANEL : RED);
    salesButton.setBackground(history ? RED : PANEL);
    JPanel top = new JPanel(new BorderLayout(0, 16));
    top.setOpaque(false);
    JPanel title = new JPanel(new BorderLayout());
    title.setOpaque(false);
    JLabel heading = label(history ? "ПРОДАЖИ" : "АВТОМОБИЛИ", 28, ink, true);
    heading.setFont(heading.getFont().deriveFont(Font.BOLD | Font.ITALIC));
    title.add(heading, BorderLayout.WEST);
    if (!history) title.add(button("+ Добавить авто", RED, () -> edit(null)), BorderLayout.EAST);
    top.add(title, BorderLayout.NORTH);

    JPanel filters = new JPanel(new BorderLayout(12, 0));
    filters.setOpaque(false);
    filters.add(
        label(history ? "Покупатель или авто" : "Поиск", 13, MUTED, false), BorderLayout.WEST);
    search.setBackground(PANEL);
    search.setForeground(ink);
    search.setCaretColor(ink);
    search.setBorder(new EmptyBorder(10, 12, 10, 12));
    filters.add(search, BorderLayout.CENTER);
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    actions.setOpaque(false);
    if (!history) actions.add(type);
    actions.add(button("Сбросить", PANEL, this::reset));
    filters.add(actions, BorderLayout.EAST);
    top.add(filters);
    top.add(info, BorderLayout.SOUTH);
    center.add(top, BorderLayout.NORTH);
    center.add(scroll);
    render();
    center.revalidate();
    center.repaint();
  }

  // Фильтруем уже загруженные данные, поэтому поиск не требует запроса к MySQL.
  private void render() {
    if (busy) return;
    grid.removeAll();
    String query = search.getText().trim().toLowerCase(Locale.ROOT);
    if (history) {
      List<SaleDto> matches =
          sales.stream()
              .filter(
                  s -> (name(s.car()) + " " + s.buyer()).toLowerCase(Locale.ROOT).contains(query))
              .toList();
      info.setText(
          "Продано: " + sales.size() + "     Выручка: " + money(controller.revenue(sales)));
      grid.setLayout(new GridLayout(0, 1, 0, 12));
      matches.forEach(s -> grid.add(saleRow(s)));
      if (matches.isEmpty()) grid.add(label("Нет продаж по запросу", 16, MUTED, false));
    } else {
      visible =
          cars.stream()
              .filter(
                  c ->
                      name(c).toLowerCase(Locale.ROOT).contains(query)
                          && (type.getSelectedIndex() == 0
                              || c.type().equals(type.getSelectedItem())))
              .toList();
      info.setText("Найдено: " + visible.size() + "     Нажмите на фото, чтобы заменить его");
      int width = scroll.getViewport().getWidth();
      int columns = width >= 840 ? 3 : width >= 540 ? 2 : 1;
      grid.setLayout(new GridLayout(0, columns, 16, 16));
      visible.forEach(c -> grid.add(carCard(c)));
      if (visible.isEmpty()) grid.add(label("Автомобили не найдены", 16, MUTED, false));
      else while (grid.getComponentCount() % columns != 0) grid.add(new JLabel());
    }
    grid.revalidate();
    grid.repaint();
  }

  private JPanel carCard(CarDto car) {
    JPanel card = new JPanel(new BorderLayout());
    card.setBackground(PANEL);
    card.add(new MotorArt(car), BorderLayout.NORTH);
    JPanel details = new JPanel(new GridLayout(0, 1, 0, 8));
    details.setOpaque(false);
    details.setBorder(new EmptyBorder(14, 14, 14, 14));
    JLabel name = label(name(car), 17, ink, true);
    name.setToolTipText(name(car));
    details.add(name);
    details.add(label(car.year() + " г.   /   " + car.horsePower() + " л. с.", 13, MUTED, false));
    details.add(label(car.sold() ? "Продано" : "В наличии", 13, MUTED, true));
    details.add(label(money(car.price()), 20, ink, true));
    details.add(button("Открыть", RED, () -> detail(car)));
    card.add(details);
    return card;
  }

  private JPanel saleRow(SaleDto sale) {
    JPanel row = new JPanel(new BorderLayout(16, 8));
    row.setBackground(PANEL);
    row.setBorder(new EmptyBorder(16, 16, 16, 16));
    JPanel labels = new JPanel(new GridLayout(2, 1, 0, 6));
    labels.setOpaque(false);
    labels.add(label(name(sale.car()) + "   /   " + money(sale.car().price()), 16, ink, true));
    JLabel buyer =
        label(
            sale.buyer()
                + "   /   "
                + sale.date().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
            13,
            MUTED,
            false);
    buyer.setToolTipText(sale.buyer());
    labels.add(buyer);
    row.add(labels);
    row.add(
        button(
            "Отменить продажу",
            RED,
            () -> {
              if (confirm("Вернуть автомобиль в наличие и удалить запись о продаже?"))
                load(() -> controller.cancelSale(sale), "Продажа отменена.");
            }),
        BorderLayout.EAST);
    return row;
  }

  private void detail(CarDto car) {
    String[] options =
        car.sold()
            ? new String[] {"Закрыть"}
            : new String[] {"Продать", "Изменить", "Удалить", "Закрыть"};
    int choice =
        JOptionPane.showOptionDialog(
            this,
            new Object[] {
              name(car),
              "Тип: " + car.type(),
              "Год: " + car.year(),
              "Мощность: " + car.horsePower() + " л. с.",
              "Цена: " + money(car.price()),
              car.sold() ? "Продано" : "В наличии"
            },
            "Карточка автомобиля",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            options,
            options[options.length - 1]);
    if (car.sold()) return;
    if (choice == 0) sell(car);
    if (choice == 1) edit(car);
    if (choice == 2 && confirm("Удалить " + name(car) + "?"))
      load(() -> controller.delete(car), "Автомобиль удалён.");
  }

  private void edit(CarDto car) {
    boolean add = car == null;
    JComboBox<String> kind = new JComboBox<>(new String[] {"Легковой", "Грузовой"});
    if (!add) kind.setSelectedItem(car.type());
    JTextField brand = new JTextField(add ? "" : car.brand(), 16);
    JTextField model = new JTextField(add ? "" : car.model());
    JTextField year = new JTextField(add ? "" : "" + car.year());
    JTextField price = new JTextField(add ? "" : car.price().toPlainString());
    JTextField hp = new JTextField(add ? "" : "" + car.horsePower());
    JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
    String[] labels = {"Тип", "Марка", "Модель", "Год выпуска", "Цена, ₸", "Мощность"};
    JComponent[] fields = {kind, brand, model, year, price, hp};
    for (int i = 0; i < fields.length; i++) {
      form.add(new JLabel(labels[i]));
      form.add(fields[i]);
    }
    if (JOptionPane.showConfirmDialog(
            this,
            form,
            add ? "Добавить авто" : "Изменить авто",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE)
        != JOptionPane.OK_OPTION) return;
    String t = (String) kind.getSelectedItem(),
        b = brand.getText(),
        m = model.getText(),
        y = year.getText(),
        p = price.getText(),
        h = hp.getText();
    load(
        () -> controller.save(add ? 0 : car.id(), false, t, b, m, y, p, h), "Автомобиль сохранён.");
  }

  private void sell(CarDto car) {
    String buyer =
        JOptionPane.showInputDialog(
            this, name(car) + " за " + money(car.price()) + "\nВведите имя покупателя:");
    if (buyer != null && confirm("Подтвердить продажу за " + money(car.price()) + "?"))
      load(() -> controller.sell(car, buyer), "Продажа оформлена.");
  }

  void refresh() {
    load(() -> {}, null);
  }

  // Все запросы к БД выполняются в фоне; done обновляет Swing в главном потоке.
  private void load(Runnable action, String success) {
    if (busy) return;
    busy = true;
    info.setText("Загрузка…");
    new SwingWorker<Void, Void>() {
      List<CarDto> newCars;
      List<SaleDto> newSales;
      boolean saved;

      protected Void doInBackground() {
        action.run();
        saved = true;
        newCars = controller.search("");
        newSales = controller.salesHistory();
        return null;
      }

      protected void done() {
        busy = false;
        try {
          get();
          cars = newCars;
          sales = newSales;
          if (success != null) reset();
          build();
          if (success != null) JOptionPane.showMessageDialog(Dashboard.this, success);
        } catch (Exception e) {
          info.setText("Ошибка. Нажмите «Обновить».");
          String message = e.getCause() == null ? e.getMessage() : e.getCause().getMessage();
          if (saved && success != null)
            message = "Изменение сохранено. Ошибка обновления: " + message;
          JOptionPane.showMessageDialog(
              Dashboard.this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
      }
    }.execute();
  }

  private JButton button(String title, Color color, Runnable action) {
    JButton b = new JButton(title);
    b.setBackground(color);
    b.setForeground(ink);
    b.setFont(new Font("SansSerif", Font.BOLD, 13));
    b.setBorder(new EmptyBorder(10, 12, 10, 12));
    b.setFocusPainted(false);
    b.setOpaque(true);
    b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    b.addActionListener(
        e -> {
          if (!busy) action.run();
        });
    return b;
  }

  private static JLabel label(String text, int size, Color color, boolean bold) {
    JLabel l = new JLabel(text);
    l.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
    l.setForeground(color);
    return l;
  }

  private static String name(CarDto c) {
    return c.brand() + " " + c.model();
  }

  private static String money(BigDecimal n) {
    return NumberFormat.getNumberInstance(Locale.forLanguageTag("ru")).format(n) + " ₸";
  }

  private boolean confirm(String text) {
    return JOptionPane.showConfirmDialog(this, text, "Подтверждение", JOptionPane.YES_NO_OPTION)
        == JOptionPane.YES_OPTION;
  }
}
