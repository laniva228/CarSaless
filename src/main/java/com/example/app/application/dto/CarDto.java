package com.example.app.application.dto;

public record CarDto(
    int id,
    String type,
    String brand,
    String model,
    int year,
    java.math.BigDecimal price,
    int horsePower,
    boolean sold) {}
