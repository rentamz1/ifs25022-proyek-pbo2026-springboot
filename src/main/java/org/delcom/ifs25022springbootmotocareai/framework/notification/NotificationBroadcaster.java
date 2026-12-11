package org.delcom.ifs25022springbootmotocareai.framework.notification;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import org.delcom.ifs25022springbootmotocareai.domain.entity.NotificationLog;
import org.delcom.ifs25022springbootmotocareai.domain.repository.INotificationPublisher;

public class NotificationBroadcaster implements INotificationPublisher {

    private static final System.Logger LOG = System.getLogger(NotificationBroadcaster.class.getName());

    private final Map<Integer, List<Consumer<NotificationLog>>> listeners = new ConcurrentHashMap<>();

    /** Mengembalikan aksi untuk membatalkan pendaftaran. */
    public Runnable register(int userId, Consumer<NotificationLog> listener) {
        List<Consumer<NotificationLog>> list =
                listeners.computeIfAbsent(userId, id -> new CopyOnWriteArrayList<>());
        list.add(listener);
        return () -> list.remove(listener);
    }

    @Override
    public void publish(NotificationLog log) {
        for (Consumer<NotificationLog> listener : listeners.getOrDefault(log.userId(), List.of())) {
            try {
                listener.accept(log);
            } catch (RuntimeException e) {
                LOG.log(System.Logger.Level.WARNING, "Gagal mengirim notifikasi ke UI", e);
            }
        }
    }
}
