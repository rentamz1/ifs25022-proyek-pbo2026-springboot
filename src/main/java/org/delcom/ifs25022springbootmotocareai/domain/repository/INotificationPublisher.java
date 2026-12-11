package org.delcom.ifs25022springbootmotocareai.domain.repository;

import org.delcom.ifs25022springbootmotocareai.domain.entity.NotificationLog;

public interface INotificationPublisher {
    void publish(NotificationLog log);
}
