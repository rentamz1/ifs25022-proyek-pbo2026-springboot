package org.delcom.ifs25022springbootmotocareai.domain.repository;

import java.util.List;
import java.util.Optional;
import org.delcom.ifs25022springbootmotocareai.domain.entity.NotificationLog;

public interface INotificationRepository extends IRepository<NotificationLog, Integer> {
    List<NotificationLog> findByUserId(int userId);

    /** Kosong bila pasangan serviceRecordId dan cycleKey sudah ada. */
    Optional<NotificationLog> saveIfAbsent(NotificationLog log);

    void markAllRead(int userId);
}
