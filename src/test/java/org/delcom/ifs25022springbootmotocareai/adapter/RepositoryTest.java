package org.delcom.ifs25022springbootmotocareai.adapter;

import static org.delcom.ifs25022springbootmotocareai.TestData.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;
import javax.sql.DataSource;
import org.delcom.ifs25022springbootmotocareai.adapter.repository.*;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.delcom.ifs25022springbootmotocareai.domain.repository.*;
import org.junit.jupiter.api.Test;

class RepositoryTest {

    @Test
    void inMemoryContract() {
        contract(new InMemoryUserRepository(), new InMemoryMotorcycleRepository(),
                new InMemoryServiceRecordRepository(), new InMemoryNotificationRepository());
    }

    @Test
    void inMemoryRepositoriesFilterOwnersAndMotorcycles() {
        InMemoryUserRepository users = new InMemoryUserRepository();
        User owner = users.save(new User(0, "owner", "h", "Owner", Role.USER, null));
        User other = users.save(new User(0, "other", "h", "Other", Role.USER, null));

        InMemoryMotorcycleRepository bikes = new InMemoryMotorcycleRepository();
        Motorcycle ownedBike = bikes.save(new Motorcycle(0, owner.id(), "A", "A 1", 2025, 100, null, NOW));
        Motorcycle otherBike = bikes.save(new Motorcycle(0, other.id(), "B", "B 1", 2025, 200, null, NOW));
        assertEquals(java.util.List.of(ownedBike), bikes.findByUserId(owner.id()));

        InMemoryServiceRecordRepository records = new InMemoryServiceRecordRepository();
        ServiceRecord ownedRecord = records.save(record(owner.id(), ownedBike.id(), "BUSI", 100,
                TODAY, TODAY.plusMonths(1), true));
        ServiceRecord otherRecord = records.save(record(other.id(), otherBike.id(), "AKI", 200,
                TODAY, TODAY.plusMonths(1), true));
        assertEquals(java.util.List.of(ownedRecord), records.findByUserId(owner.id()));
        records.deleteByMotorcycleId(ownedBike.id());
        assertEquals(java.util.List.of(otherRecord), records.findAll());

        InMemoryNotificationRepository notifications = new InMemoryNotificationRepository();
        notifications.saveIfAbsent(new NotificationLog(0, owner.id(), ownedRecord.id(), "K1", "t", "m",
                false, NOW));
        notifications.saveIfAbsent(new NotificationLog(0, other.id(), otherRecord.id(), "K1", "t", "m",
                false, NOW));
        assertEquals(1, notifications.findByUserId(owner.id()).size());
        notifications.markAllRead(owner.id());
        assertTrue(notifications.findByUserId(owner.id()).getFirst().read());
        assertFalse(notifications.findByUserId(other.id()).getFirst().read());
    }

    @Test
    void jdbcContractOnH2() {
        DataSource source = h2();
        SchemaInitializer.initialize(source);
        SchemaInitializer.initialize(source);
        contract(new JdbcUserRepository(source), new JdbcMotorcycleRepository(source),
                new JdbcServiceRecordRepository(source), new JdbcNotificationRepository(source));
    }

    private void contract(IUserRepository users, IMotorcycleRepository bikes,
                          IServiceRecordRepository records, INotificationRepository notes) {
        User user = users.save(new User(0, "u", "h", "U", Role.USER, null));
        users.save(new User(user.id(), "u", "h", "Baru", Role.USER, "/uploads/a.png"));
        assertEquals("Baru", users.findByUsername("u").orElseThrow().fullName());
        assertEquals(1, users.findAll().size());

        Motorcycle bike = bikes.save(new Motorcycle(0, user.id(), "A", "B", 2025, 1, null, NOW));
        bikes.save(bike.withOdometer(5));
        assertEquals(5, bikes.findByUserId(user.id()).getFirst().currentOdometer());

        ServiceRecord first = records.save(record(user.id(), bike.id(), "BUSI", 900, TODAY, TODAY, true));
        records.save(record(user.id(), bike.id(), "AKI", 900, TODAY, TODAY, true));
        assertEquals(2, records.findByUserId(user.id()).size());
        assertEquals("BUSI", records.findById(first.id()).orElseThrow().partCode());

        NotificationLog log = new NotificationLog(0, user.id(), first.id(), "K1", "t", "m", false, NOW);
        assertTrue(notes.saveIfAbsent(log).isPresent());
        assertTrue(notes.saveIfAbsent(log).isEmpty());
        assertTrue(notes.saveIfAbsent(
                new NotificationLog(0, user.id(), first.id(), "K2", "t", "m", false, NOW)).isPresent());
        int other = records.findAll().stream().filter(r -> r.id() != first.id()).findFirst().orElseThrow().id();
        assertTrue(notes.saveIfAbsent(
                new NotificationLog(0, user.id(), other, "K1", "t", "m", false, NOW)).isPresent());
        notes.markAllRead(user.id());
        assertTrue(notes.findByUserId(user.id()).stream().allMatch(NotificationLog::read));
        notes.findAll().forEach(n -> notes.deleteById(n.id()));

        records.deleteByMotorcycleId(bike.id());
        assertTrue(records.findAll().isEmpty());
        bikes.deleteById(bike.id());
        assertTrue(bikes.findById(bike.id()).isEmpty());
    }

    @Test
    void jdbcErrorsAreWrapped() throws SQLException {
        DataSource broken = mock(DataSource.class);
        when(broken.getConnection()).thenThrow(new SQLException("mati", "08001"));
        JdbcUserRepository users = new JdbcUserRepository(broken);
        assertThrows(IllegalStateException.class, () -> SchemaInitializer.initialize(broken));
        assertThrows(IllegalStateException.class, users::findAll);
        assertThrows(IllegalStateException.class, () -> users.deleteById(1));
        assertThrows(IllegalStateException.class,
                () -> users.save(new User(0, "u", "h", "U", Role.USER, null)));

        NotificationLog log = new NotificationLog(0, 1, 1, "K", "t", "m", false, NOW);
        assertThrows(IllegalStateException.class,
                () -> new JdbcNotificationRepository(broken).saveIfAbsent(log));
        DataSource closed = mock(DataSource.class);
        when(closed.getConnection()).thenThrow(new IllegalStateException("tutup"));
        assertThrows(IllegalStateException.class,
                () -> new JdbcNotificationRepository(closed).saveIfAbsent(log));
    }
}
