package org.delcom.ifs25022springbootmotocareai.adapter.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.delcom.ifs25022springbootmotocareai.domain.entity.NotificationLog;
import org.delcom.ifs25022springbootmotocareai.domain.repository.INotificationRepository;

public class JdbcNotificationRepository extends JdbcRepository<NotificationLog>
        implements INotificationRepository {

    private static final String UNIQUE_VIOLATION = "23505";

    public JdbcNotificationRepository(DataSource dataSource) {
        super(dataSource, "notification_logs", List.of("user_id", "service_record_id", "cycle_key",
                "title", "message", "is_read", "sent_at"));
    }

    @Override
    protected NotificationLog map(ResultSet rs) throws SQLException {
        return new NotificationLog(rs.getInt("id"), rs.getInt("user_id"), rs.getInt("service_record_id"),
                rs.getString("cycle_key"), rs.getString("title"), rs.getString("message"),
                rs.getBoolean("is_read"), rs.getObject("sent_at", LocalDateTime.class));
    }

    @Override
    protected List<Object> values(NotificationLog n) {
        return List.of(n.userId(), n.serviceRecordId(), n.cycleKey(), n.title(), n.message(),
                n.read(), n.sentAt());
    }

    @Override
    protected int idOf(NotificationLog n) {
        return n.id();
    }

    @Override
    public List<NotificationLog> findByUserId(int userId) {
        return findWhere("user_id", userId);
    }

    @Override
    public Optional<NotificationLog> saveIfAbsent(NotificationLog log) {
        try {
            return Optional.of(save(log));
        } catch (IllegalStateException e) {
            if (e.getCause() instanceof SQLException sql && UNIQUE_VIOLATION.equals(sql.getSQLState())) {
                return Optional.empty();
            }
            throw e;
        }
    }

    @Override
    public void markAllRead(int userId) {
        execute("UPDATE notification_logs SET is_read = TRUE WHERE user_id = ?", List.of(userId));
    }
}
