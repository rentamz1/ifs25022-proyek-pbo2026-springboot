package org.delcom.ifs25022springbootmotocareai.adapter.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IRepository;

/**
 * Nama tabel dan kolom berasal dari konstanta di subclass; nilai selalu lewat parameter.
 * Teks SQL disusun sekali di constructor sehingga tidak ada query yang dirangkai saat dieksekusi.
 */
public abstract class JdbcRepository<T> implements IRepository<T, Integer> {

    private final DataSource dataSource;
    private final String table;
    private final String insertSql;
    private final String updateSql;
    private final String selectAllSql;

    protected JdbcRepository(DataSource dataSource, String table, List<String> columns) {
        this.dataSource = dataSource;
        this.table = table;
        this.insertSql = "INSERT INTO " + table + " (" + String.join(", ", columns) + ") VALUES ("
                + String.join(", ", Collections.nCopies(columns.size(), "?")) + ")";
        this.updateSql = "UPDATE " + table + " SET " + String.join(" = ?, ", columns) + " = ? WHERE id = ?";
        this.selectAllSql = "SELECT * FROM " + table + " ORDER BY id DESC";
    }

    protected abstract T map(ResultSet rs) throws SQLException;

    /** Urutan nilai harus sama dengan urutan kolom. */
    protected abstract List<Object> values(T entity);

    protected abstract int idOf(T entity);

    @Override
    public T save(T entity) {
        List<Object> params = new ArrayList<>(values(entity));
        if (idOf(entity) != 0) {
            params.add(idOf(entity));
            execute(updateSql, params);
            return entity;
        }
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(insertSql, new String[]{"id"})) {
            bind(statement, params);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return findById(keys.getInt(1)).orElseThrow();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan data", e);
        }
    }

    @Override
    public Optional<T> findById(Integer id) {
        return findWhere("id", id).stream().findFirst();
    }

    @Override
    public List<T> findAll() {
        return query(selectAllSql, List.of());
    }

    @Override
    public void deleteById(Integer id) {
        deleteWhere("id", id);
    }

    protected List<T> findWhere(String column, Object value) {
        return query("SELECT * FROM " + table + " WHERE " + column + " = ? ORDER BY id DESC", List.of(value));
    }

    protected void deleteWhere(String column, Object value) {
        execute("DELETE FROM " + table + " WHERE " + column + " = ?", List.of(value));
    }

    protected void execute(String sql, List<Object> params) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengubah data", e);
        }
    }

    private List<T> query(String sql, List<Object> params) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet rs = statement.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(map(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca data", e);
        }
    }

    private static void bind(PreparedStatement statement, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            statement.setObject(i + 1, params.get(i));
        }
    }
}