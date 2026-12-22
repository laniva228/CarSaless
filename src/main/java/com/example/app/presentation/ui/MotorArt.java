package com.example.app.presentation.ui;

import com.example.app.application.dto.CarDto;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

// Фотографии хранятся отдельно от MySQL по номеру автомобиля.
final class MotorArt extends JPanel {
  private final CarDto car;

  MotorArt(CarDto c) {
    car = c;
    photo = StockPhotos.find(c);
    setPreferredSize(new Dimension(230, 181));
    setOpaque(false);
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    setToolTipText("Нажмите, чтобы выбрать фото или вернуть исходный вид");
    addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e) && !busy) choose();
          }
        });
    if (Files.isRegularFile(file())) loadPhoto(file(), false);
  }

  private BufferedImage photo;
  private boolean busy;

  private Path file() {
    return Path.of("photos", car.id() + ".png").toAbsolutePath();
  }

  private void choose() {
    if (Files.isRegularFile(file())) {
      int answer =
          JOptionPane.showOptionDialog(
              this,
              "Фото автомобиля № " + car.id(),
              "Фотография",
              JOptionPane.DEFAULT_OPTION,
              JOptionPane.QUESTION_MESSAGE,
              null,
              new String[] {"Заменить фото", "Сбросить фото", "Закрыть"},
              "Закрыть");
      if (answer == 1) {
        if (JOptionPane.showConfirmDialog(
                this,
                "Удалить копию из папки photos и вернуть исходный вид?",
                "AutoCity",
                JOptionPane.YES_NO_OPTION)
            == 0) {
          try {
            Files.deleteIfExists(file());
            photo = StockPhotos.find(car);
            repaint();
          } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
          }
        }
        return;
      }
      if (answer != 0) return;
    }
    JFileChooser pick = new JFileChooser();
    pick.setFileFilter(new FileNameExtensionFilter("Изображения JPG и PNG", "jpg", "jpeg", "png"));
    pick.setAcceptAllFileFilterUsed(false);
    if (pick.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
      Path source = pick.getSelectedFile().toPath();
      if (!source.toAbsolutePath().normalize().equals(file().normalize())) loadPhoto(source, true);
    }
  }

  private void loadPhoto(Path source, boolean save) {
    busy = true;
    new SwingWorker<BufferedImage, Void>() {
      protected BufferedImage doInBackground() throws IOException {
        BufferedImage img = scalePhoto(source);
        if (save) {
          Path folder = Files.createDirectories(file().getParent());
          Path temp = Files.createTempFile(folder, "car-", ".tmp");
          try {
            if (!ImageIO.write(img, "png", temp.toFile()))
              throw new IOException("Не удалось сохранить PNG");
            Files.move(temp, file(), StandardCopyOption.REPLACE_EXISTING);
          } finally {
            Files.deleteIfExists(temp);
          }
        }
        return img;
      }

      protected void done() {
        busy = false;
        try {
          photo = get();
        } catch (Exception ex) {
          if (save)
            JOptionPane.showMessageDialog(
                MotorArt.this,
                "Не удалось добавить фото. Проверьте файл и права на папку photos. "
                    + ex.getMessage());
        }
        repaint();
      }
    }.execute();
  }

  private static BufferedImage scalePhoto(Path source) throws IOException {
    BufferedImage img = ImageIO.read(source.toFile());
    if (img == null) throw new IOException("Нужен JPG или PNG");
    double scale = Math.min(1, 1200.0 / Math.max(img.getWidth(), img.getHeight()));
    if (scale == 1) return img;
    BufferedImage small =
        new BufferedImage(
            Math.max(1, (int) (img.getWidth() * scale)),
            Math.max(1, (int) (img.getHeight() * scale)),
            BufferedImage.TYPE_INT_ARGB);
    Graphics2D canvas = small.createGraphics();
    canvas.setRenderingHint(
        RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    canvas.drawImage(img, 0, 0, small.getWidth(), small.getHeight(), null);
    canvas.dispose();
    return small;
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    Graphics2D g = (Graphics2D) graphics.create();
    int w = getWidth(), h = getHeight();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setColor(new Color(0x37393f));
    g.fillRoundRect(0, 0, w, h, 8, 8);
    if (photo != null) {
      g.clip(new RoundRectangle2D.Double(0, 0, w, h, 8, 8));
      double x = w / (double) photo.getWidth(), y = h / (double) photo.getHeight();
      double scale = photo == StockPhotos.find(car) ? Math.max(x, y) : Math.min(x, y);
      int pw = (int) Math.ceil(photo.getWidth() * scale),
          ph = (int) Math.ceil(photo.getHeight() * scale);
      g.setRenderingHint(
          RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      g.drawImage(photo, (w - pw) / 2, (h - ph) / 2, pw, ph, null);
    } else {
      g.setColor(Dashboard.ink);
      g.setFont(new Font("SansSerif", 1, 15));
      String text = "+  Добавить фото";
      g.drawString(text, (w - g.getFontMetrics().stringWidth(text)) / 2, h / 2 + 6);
    }
    g.dispose();
  }
}
