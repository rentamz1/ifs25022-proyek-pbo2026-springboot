package org.delcom.ifs25022springbootmotocareai.domain.entity;

import java.time.LocalDateTime;

public record NotificationLog(int id, int userId, int serviceRecordId, String cycleKey, String title,
                              String message, boolean read, LocalDateTime sentAt) {
}
