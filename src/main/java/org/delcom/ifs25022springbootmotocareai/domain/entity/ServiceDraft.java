package org.delcom.ifs25022springbootmotocareai.domain.entity;

import java.time.LocalDate;

public record ServiceDraft(int motorcycleId, String partCode, int serviceOdometer, int intervalKm,
                           int intervalMonths, LocalDate serviceDate, long cost, String notes,
                           String imagePath, boolean reminderEnabled) {
}
