package com.example.app.application.dto;

import java.time.LocalDateTime;

public record SaleDto(int id, CarDto car, String buyer, LocalDateTime date) {}
