package org.delcom.ifs25022springbootmotocareai.adapter.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Role;
import org.delcom.ifs25022springbootmotocareai.domain.entity.User;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;

public class JdbcUserRepository extends JdbcRepository<User> implements IUserRepository {

    public JdbcUserRepository(DataSource dataSource) {
        super(dataSource, "users", List.of("username", "password_hash", "full_name", "role", "photo_path"));
    }

    @Override
    protected User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"),
                rs.getString("full_name"), Role.valueOf(rs.getString("role")), rs.getString("photo_path"));
    }

    @Override
    protected List<Object> values(User u) {
        return Arrays.asList(u.username(), u.passwordHash(), u.fullName(), u.role().name(), u.photoPath());
    }

    @Override
    protected int idOf(User u) {
        return u.id();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findWhere("username", username).stream().findFirst();
    }
}
