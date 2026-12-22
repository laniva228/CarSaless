package com.example.app.domain.entity;

public record Engine(int horsePower) {
  public Engine {
    if (horsePower <= 0) throw new IllegalArgumentException("Мощность должна быть больше 0");
  }
}
