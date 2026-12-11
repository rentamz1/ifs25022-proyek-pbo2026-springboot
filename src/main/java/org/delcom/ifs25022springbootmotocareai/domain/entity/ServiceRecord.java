package org.delcom.ifs25022springbootmotocareai.domain.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;

public record ServiceRecord(int id, int userId, int motorcycleId, String partCode, String partName,
                            Subsystem subsystem, int serviceOdometer, int intervalKm, int nextDueOdometer,
                            int intervalMonths, LocalDate serviceDate, LocalDate nextDueDate, long cost,
                            String notes, String imagePath, boolean reminderEnabled, LocalDateTime createdAt) {

    public ServiceRecord {
        if (imagePath == null || imagePath.isBlank()) {
            imagePath = SparePartCatalog.find(partCode).map(SparePart::imagePath)
                    .orElse(Motorcycle.DEFAULT_IMAGE);
        }
    }

    public long remainingKm(int currentOdometer) {
        return (long) nextDueOdometer - currentOdometer;
    }

    public long remainingDays(LocalDate today) {
        return ChronoUnit.DAYS.between(today, nextDueDate);
    }

    public long usedKm(int currentOdometer) {
        return Math.max(0L, (long) currentOdometer - serviceOdometer);
    }

    public Period usedPeriod(LocalDate today) {
        return Period.between(serviceDate, today);
    }

    public HealthStatus status(int currentOdometer, LocalDate today) {
        return HealthStatus.evaluate(remainingKm(currentOdometer), remainingDays(today));
    }

    /** Siklus aktif: catatan terbaru untuk tiap pasangan motor dan komponen. */
    public static List<ServiceRecord> latestPerPart(Collection<ServiceRecord> records) {
        Comparator<ServiceRecord> order = Comparator.comparing(ServiceRecord::serviceDate)
                .thenComparingInt(ServiceRecord::serviceOdometer)
                .thenComparingInt(ServiceRecord::id);
        Map<String, ServiceRecord> latest = new LinkedHashMap<>();
        for (ServiceRecord item : records) {
            latest.merge(item.motorcycleId() + ":" + item.partCode(), item, BinaryOperator.maxBy(order));
        }
        return List.copyOf(latest.values());
    }
}
