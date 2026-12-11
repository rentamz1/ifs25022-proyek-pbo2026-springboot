package org.delcom.ifs25022springbootmotocareai.usecase;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.delcom.ifs25022springbootmotocareai.domain.repository.*;

public class ReminderUseCase {

    private final IServiceRecordRepository records;
    private final IMotorcycleRepository motorcycles;
    private final INotificationRepository notifications;
    private final INotificationPublisher publisher;
    private final Clock clock;

    public ReminderUseCase(IServiceRecordRepository records, IMotorcycleRepository motorcycles,
                           INotificationRepository notifications, INotificationPublisher publisher,
                           Clock clock) {
        this.records = records;
        this.motorcycles = motorcycles;
        this.notifications = notifications;
        this.publisher = publisher;
        this.clock = clock;
    }

    public void evaluate() {
        for (ServiceRecord item : ServiceRecord.latestPerPart(records.findAll())) {
            if (item.reminderEnabled()) {
                motorcycles.findById(item.motorcycleId()).ifPresent(m -> evaluate(item, m));
            }
        }
    }

    private void evaluate(ServiceRecord item, Motorcycle motorcycle) {
        LocalDate today = LocalDate.now(clock);
        String subject = item.partName() + " pada " + motorcycle.name();
        long cycles = ChronoUnit.DAYS.between(item.serviceDate(), today) / 30;
        if (SparePartCatalog.ENGINE_OIL.equals(item.partCode()) && cycles >= 1) {
            send(item, "MONTHLY_OIL_" + cycles, "Pengingat oli bulanan", "Periksa " + subject + ".");
        }
        HealthStatus status = item.status(motorcycle.currentOdometer(), today);
        if (status == HealthStatus.SEGERA_GANTI) {
            send(item, "DUE_SOON_" + item.nextDueDate(), "Segera ganti", subject + " mendekati batas pakai.");
        } else if (status == HealthStatus.LEWAT_BATAS) {
            send(item, "OVERDUE_" + item.nextDueDate(), "Lewat batas", subject + " sudah melewati batas pakai.");
        }
    }

    private void send(ServiceRecord item, String cycleKey, String title, String message) {
        Optional<NotificationLog> saved = notifications.saveIfAbsent(new NotificationLog(0, item.userId(),
                item.id(), cycleKey, title, message, false, LocalDateTime.now(clock)));
        saved.ifPresent(publisher::publish);
    }

    public List<NotificationLog> list(int userId) {
        return notifications.findByUserId(userId).stream()
                .sorted(Comparator.comparing(NotificationLog::sentAt)
                        .thenComparingInt(NotificationLog::id).reversed())
                .toList();
    }

    public long unreadCount(int userId) {
        return notifications.findByUserId(userId).stream().filter(n -> !n.read()).count();
    }

    public void markAllRead(int userId) {
        notifications.markAllRead(userId);
    }
}
