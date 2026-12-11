package org.delcom.ifs25022springbootmotocareai.adapter.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import javax.sql.DataSource;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Motorcycle;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IMotorcycleRepository;

public class JdbcMotorcycleRepository extends JdbcRepository<Motorcycle> implements IMotorcycleRepository {

    public JdbcMotorcycleRepository(DataSource dataSource) {
        super(dataSource, "motorcycles", List.of("user_id", "name", "plate_number", "production_year",
                "current_odometer", "image_path", "created_at"));
    }

    @Override
    protected Motorcycle map(ResultSet rs) throws SQLException {
        return new Motorcycle(rs.getInt("id"), rs.getInt("user_id"), rs.getString("name"),
                rs.getString("plate_number"), rs.getInt("production_year"), rs.getInt("current_odometer"),
                rs.getString("image_path"), rs.getObject("created_at", LocalDateTime.class));
    }

    @Override
    protected List<Object> values(Motorcycle m) {
        return List.of(m.userId(), m.name(), m.plateNumber(), m.year(), m.currentOdometer(),
                m.imagePath(), m.createdAt());
    }

    @Override
    protected int idOf(Motorcycle m) {
        return m.id();
    }

    @Override
    public List<Motorcycle> findByUserId(int userId) {
        return findWhere("user_id", userId);
    }
}
