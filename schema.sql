CREATE DATABASE IF NOT EXISTS car_sales CHARACTER SET utf8mb4;
USE car_sales;
CREATE TABLE cars (
  id INT AUTO_INCREMENT PRIMARY KEY,
  type VARCHAR(20) NOT NULL,
  brand VARCHAR(50) NOT NULL,
  model VARCHAR(50) NOT NULL,
  year INT NOT NULL,
  price DECIMAL(12,2) NOT NULL,
  horse_power INT NOT NULL,
  sold BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE sales (
  id INT AUTO_INCREMENT PRIMARY KEY,
  car_id INT NOT NULL UNIQUE,
  buyer VARCHAR(100) NOT NULL,
  sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (car_id) REFERENCES cars(id)
);
INSERT INTO cars(type,brand,model,year,price,horse_power) VALUES
('Легковой','Toyota','Camry',2023,16500000,181),
('Легковой','Hyundai','Tucson',2022,13900000,150),
('Грузовой','KamAZ','5490',2021,32000000,400);
