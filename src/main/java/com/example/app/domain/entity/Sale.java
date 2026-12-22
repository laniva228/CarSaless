package com.example.app.domain.entity;

/** Агрегация: продажа ссылается на автомобиль, который существует независимо от неё. */
public record Sale(int id, Vehicle vehicle, String buyer, java.time.LocalDateTime date) {}
