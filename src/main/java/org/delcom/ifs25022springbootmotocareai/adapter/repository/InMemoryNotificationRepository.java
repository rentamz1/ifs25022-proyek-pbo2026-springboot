package org.delcom.ifs25022springbootmotocareai.adapter.repository;

import java.util.List;
import java.util.Optional;
import org.delcom.ifs25022springbootmotocareai.domain.entity.NotificationLog;
import org.delcom.ifs25022springbootmotocareai.domain.repository.INotificationRepository;

public class InMemoryNotificationRepository extends InMemoryRepository<NotificationLog>
        implements INotificationRepository {

    @Override
    protected int idOf(NotificationLog n) {
        return n.id();
    }

    @Override
    protected NotificationLog withId(NotificationLog n, int id) {
        return new NotificationLog(id, n.userId(), n.serviceRecordId(), n.cycleKey(), n.title(),
                n.message(), n.read(), n.sentAt());
    }

    @Override
    public List<NotificationLog> findByUserId(int userId) {
        return findAll().stream().filter(n -> n.userId() == userId).toList();
    }

    @Override
    public synchronized Optional<NotificationLog> saveIfAbsent(NotificationLog log) {
        boolean exists = findAll().stream().anyMatch(n -> n.serviceRecordId() == log.serviceRecordId()
                && n.cycleKey().equals(log.cycleKey()));
        return exists ? Optional.empty() : Optional.of(save(log));
    }

    @Override
    public void markAllRead(int userId) {
        findByUserId(userId).forEach(n -> save(new NotificationLog(n.id(), n.userId(), n.serviceRecordId(),
                n.cycleKey(), n.title(), n.message(), true, n.sentAt())));
    }
}
