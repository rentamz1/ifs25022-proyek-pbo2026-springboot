package org.delcom.ifs25022springbootmotocareai.adapter.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import javax.sql.DataSource;
import org.delcom.ifs25022springbootmotocareai.domain.entity.ServiceRecord;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Subsystem;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IServiceRecordRepository;

public class JdbcServiceRecordRepository extends JdbcRepository<ServiceRecord>
        implements IServiceRecordRepository {

    public JdbcServiceRecordRepository(DataSource dataSource) {
        super(dataSource, "service_records", List.of("user_id", "motorcycle_id", "part_code", "part_name",
                "subsystem", "service_odometer", "interval_km", "next_due_odometer", "interval_months",
                "service_date", "next_due_date", "cost", "notes", "image_path", "reminder_enabled",
                "created_at"));
    }

    @Override
    protected ServiceRecord map(ResultSet rs) throws SQLException {
        return new ServiceRecord(rs.getInt("id"), rs.getInt("user_id"), rs.getInt("motorcycle_id"),
                rs.getString("part_code"), rs.getString("part_name"),
                Subsystem.valueOf(rs.getString("subsystem")), rs.getInt("service_odometer"),
                rs.getInt("interval_km"), rs.getInt("next_due_odometer"), rs.getInt("interval_months"),
                rs.getObject("service_date", LocalDate.class), rs.getObject("next_due_date", LocalDate.class),
                rs.getLong("cost"), rs.getString("notes"), rs.getString("image_path"),
                rs.getBoolean("reminder_enabled"), rs.getObject("created_at", LocalDateTime.class));
    }

    @Override
    protected List<Object> values(ServiceRecord r) {
        return Arrays.asList(r.userId(), r.motorcycleId(), r.partCode(), r.partName(), r.subsystem().name(),
                r.serviceOdometer(), r.intervalKm(), r.nextDueOdometer(), r.intervalMonths(), r.serviceDate(),
                r.nextDueDate(), r.cost(), r.notes(), r.imagePath(), r.reminderEnabled(), r.createdAt());
    }

    @Override
    protected int idOf(ServiceRecord r) {
        return r.id();
    }

    @Override
    public List<ServiceRecord> findByUserId(int userId) {
        return findWhere("user_id", userId);
    }

    @Override
    public void deleteByMotorcycleId(int motorcycleId) {
        deleteWhere("motorcycle_id", motorcycleId);
    }
}
