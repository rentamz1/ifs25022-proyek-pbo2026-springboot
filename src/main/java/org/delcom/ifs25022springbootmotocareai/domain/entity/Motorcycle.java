package org.delcom.ifs25022springbootmotocareai.domain.entity;

import java.time.LocalDateTime;

public record Motorcycle(int id, int userId, String name, String plateNumber, int year,
                         int currentOdometer, String imagePath, LocalDateTime createdAt) {

    public static final String DEFAULT_IMAGE = "/images/parts/motorcycle-default.svg";

    public Motorcycle {
        if (imagePath == null || imagePath.isBlank()) {
            imagePath = DEFAULT_IMAGE;
        }
    }

    public Motorcycle withOdometer(int odometer) {
        return new Motorcycle(id, userId, name, plateNumber, year, odometer, imagePath, createdAt);
    }
}
