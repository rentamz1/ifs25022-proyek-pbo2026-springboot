package org.delcom.ifs25022springbootmotocareai.usecase;

import static org.delcom.ifs25022springbootmotocareai.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.delcom.ifs25022springbootmotocareai.adapter.ai.InMemoryMechanicAdvisorAiService;
import org.delcom.ifs25022springbootmotocareai.adapter.repository.*;
import org.delcom.ifs25022springbootmotocareai.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.delcom.ifs25022springbootmotocareai.domain.exception.*;
import org.junit.jupiter.api.Test;

class UseCaseTest {

    private final InMemoryUserRepository users = new InMemoryUserRepository();
    private final InMemoryMotorcycleRepository bikes = new InMemoryMotorcycleRepository();
    private final InMemoryServiceRecordRepository records = new InMemoryServiceRecordRepository();
    private final InMemoryNotificationRepository notes = new InMemoryNotificationRepository();
    private final BCryptPasswordHasher hasher = new BCryptPasswordHasher();
    private final MotorcycleUseCase garage = new MotorcycleUseCase(bikes, records, CLOCK);
    private final ServiceRecordUseCase services = new ServiceRecordUseCase(records, bikes, garage, CLOCK);

    private Motorcycle bike() throws DomainException {
        return garage.add(1, "Aerox", "bb 1", 2025, 1000, null);
    }

    private ServiceDraft draft(int bikeId, String code, int odo, int km, int months, int daysAgo) {
        return new ServiceDraft(bikeId, code, odo, km, months, TODAY.minusDays(daysAgo), 100, "n", null, true);
    }

    @Test
    void authAndProfile() throws DomainException {
        AuthUseCase auth = new AuthUseCase(users, hasher);
        UserUseCase profile = new UserUseCase(users, hasher);
        User user = auth.register("budi", "Budi", "rahasia12");
        assertEquals(user, auth.login("budi", "rahasia12"));
        assertThrows(ValidationException.class, () -> auth.login("budi", "salah"));
        assertThrows(ValidationException.class, () -> auth.login("x", "salah"));
        assertThrows(ValidationException.class, () -> auth.register(null, "B", "rahasia12"));
        assertThrows(ValidationException.class, () -> auth.register(" ", "B", "rahasia12"));
        assertThrows(ValidationException.class, () -> auth.register("c", "C", null));
        assertThrows(ValidationException.class, () -> auth.register("c", "C", "pendek"));
        assertThrows(ValidationException.class, () -> auth.register("budi", "B", "rahasia12"));

        User admin = auth.ensureRootAdmin("admin", "admin");
        assertEquals(admin, auth.ensureRootAdmin("admin", "lain"));
        assertEquals(2, profile.listUsers(admin).size());
        assertThrows(ValidationException.class, () -> profile.listUsers(user));
        assertThrows(EntityNotFoundException.class, () -> profile.getUser(99));

        assertEquals(user.passwordHash(), profile.updateProfile(user.id(), "B1", null).passwordHash());
        assertEquals(user.passwordHash(), profile.updateProfile(user.id(), "B2", "").passwordHash());
        assertNotEquals(user.passwordHash(),
                profile.updateProfile(user.id(), "B3", "barubaru1").passwordHash());
        assertEquals("/uploads/p.png", profile.updatePhoto(user.id(), "/uploads/p.png").photoPath());
    }

    @Test
    void garageRules() throws DomainException {
        Motorcycle bike = bike();
        assertEquals("BB 1", bike.plateNumber());
        assertEquals(1, garage.list(1, null).size());
        assertEquals(0, garage.list(1, "vario").size());
        assertThrows(EntityNotFoundException.class, () -> garage.get(2, bike.id()));
        assertThrows(ValidationException.class, () -> garage.add(1, "a".repeat(201), "B", 2025, 0, null));
        assertThrows(ValidationException.class, () -> garage.add(1, "A", "B".repeat(21), 2025, 0, null));
        assertThrows(ValidationException.class, () -> garage.add(1, "A", "B", 1900, 0, null));
        assertThrows(ValidationException.class, () -> garage.add(1, "A", "B", 2028, 0, null));
        assertThrows(ValidationException.class, () -> garage.add(1, "A", "B", 2025, -1, null));
        assertEquals("Vario", garage.update(1, bike.id(), "Vario", "B", 2024, 1000, null).name());
        assertEquals(1500, garage.updateOdometer(1, bike.id(), 1500).currentOdometer());
        assertThrows(ValidationException.class, () -> garage.updateOdometer(1, bike.id(), 1));
        services.create(1, draft(bike.id(), "BUSI", 1500, 100, 1, 0));
        garage.delete(1, bike.id());
        assertTrue(records.findAll().isEmpty());
        assertTrue(bikes.findAll().isEmpty());
    }

    @Test
    void dailyMileage() throws DomainException {
        Motorcycle bike = bike();
        services.create(1, draft(bike.id(), "BUSI", 1000, 100, 1, 10));
        assertTrue(garage.kmPerDay(1, bike.id()).isEmpty());
        ServiceRecord sameDay = services.create(1, draft(bike.id(), "AKI", 1100, 100, 1, 10));
        assertTrue(garage.kmPerDay(1, bike.id()).isEmpty());
        services.update(1, sameDay.id(), draft(bike.id(), "AKI", 1000, 100, 1, 0));
        assertTrue(garage.kmPerDay(1, bike.id()).isEmpty());
        services.update(1, sameDay.id(), draft(bike.id(), "AKI", 1100, 100, 1, 0));
        assertEquals(10.0, garage.kmPerDay(1, bike.id()).orElseThrow(), 0.001);
    }

    @Test
    void dailyMileageIgnoresOtherMotorcycles() throws DomainException {
        Motorcycle requested = bike();
        Motorcycle unrelated = garage.add(1, "Vario", "BB 2", 2025, 500, null);
        records.save(record(1, unrelated.id(), "BUSI", 500, TODAY.minusDays(2), TODAY.plusMonths(1), true));

        assertTrue(garage.kmPerDay(1, requested.id()).isEmpty());
    }

    @Test
    void serviceValidationAndListing() throws DomainException {
        Motorcycle bike = bike();
        int id = bike.id();
        for (ServiceDraft bad : List.of(draft(id, "X", 1, 1, 1, 0), draft(id, "BUSI", -1, 1, 1, 0),
                draft(id, "BUSI", 1, 0, 1, 0), draft(id, "BUSI", 1, 1, 0, 0), draft(id, "BUSI", 1, 1, 1, -1),
                new ServiceDraft(id, "BUSI", 1, 1, 1, null, 0, null, null, true),
                new ServiceDraft(id, "BUSI", 1, 1, 1, TODAY, -1, null, null, true))) {
            assertThrows(ValidationException.class, () -> services.create(1, bad));
        }
        ServiceRecord plug = services.create(1, draft(id, "BUSI", 900, 100, 1, 3));
        services.create(1, draft(id, "AKI", 1200, 5000, 12, 0));
        assertEquals(1200, garage.get(1, id).currentOdometer());
        for (SortOption sort : SortOption.values()) {
            assertEquals(2, services.list(1, null, null, null, sort).size());
        }
        assertEquals(1, services.list(1, id, Subsystem.KELISTRIKAN, "busi", SortOption.NEWEST).size());
        assertEquals(0, services.list(1, 99, null, "", SortOption.NEWEST).size());
        assertEquals(0, services.list(1, id, Subsystem.TRANSMISI, "", SortOption.NEWEST).size());
        assertEquals(200, services.totalCost(1));
        assertEquals(1L, services.countByStatus(1, null).get(HealthStatus.LEWAT_BATAS));
        assertEquals(0L, services.countByStatus(1, Subsystem.TRANSMISI).get(HealthStatus.AMAN));
        assertEquals(1L, services.countByStatus(1, Subsystem.KELISTRIKAN).get(HealthStatus.AMAN));

        User admin = new User(9, "a", "h", "A", Role.ADMIN, null);
        assertEquals(2, services.listForAdmin(admin, 1).size());
        assertThrows(ValidationException.class,
                () -> services.listForAdmin(new User(8, "u", "h", "U", Role.USER, null), 1));
        assertThrows(EntityNotFoundException.class, () -> services.get(2, plug.id()));
        assertEquals(1200, services.markReplaced(1, plug.id()).serviceOdometer());
        services.delete(1, plug.id());
        assertEquals(2, records.findAll().size());
    }

    @Test
    void scheduleByMonth() throws DomainException {
        Motorcycle bike = bike();
        services.create(1, draft(bike.id(), "BUSI", 1000, 50000, 1, 14));
        services.create(1, draft(bike.id(), "AKI", 1000, 50000, 12, 14));
        services.create(1, draft(bike.id(), "BAN", 1000, 100, 12, 14));
        garage.updateOdometer(1, bike.id(), 1200);
        assertEquals("BAN", services.schedule(1, ScheduleFilter.THIS_MONTH).getFirst().partCode());
        assertEquals("BUSI", services.schedule(1, ScheduleFilter.NEXT_MONTH).getFirst().partCode());
        assertEquals(3, services.schedule(1, ScheduleFilter.ALL).size());
    }

    @Test
    void projectionUsesDailyMileage() throws DomainException {
        Motorcycle bike = bike();
        ServiceRecord far = services.create(1, draft(bike.id(), "AKI", 1000, 50000, 12, 14));
        ServiceRecord near = services.create(1, draft(bike.id(), "BUSI", 1100, 100, 12, 4));
        assertEquals(TODAY.plusDays(10), services.projectedDueDate(near));
        assertEquals(far.nextDueDate(), services.projectedDueDate(far));
    }

    @Test
    void remindersAreIdempotent() throws DomainException {
        Motorcycle first = bike();
        Motorcycle second = bike();
        List<NotificationLog> sent = new ArrayList<>();
        ReminderUseCase reminders = new ReminderUseCase(records, bikes, notes, sent::add, CLOCK);
        records.save(record(1, first.id(), "OLI_MESIN", 9000, TODAY.minusDays(60), TODAY.plusDays(100), true));
        records.save(record(1, first.id(), "BUSI", 1100, TODAY, TODAY.plusDays(100), true));
        records.save(record(1, first.id(), "AKI", 900, TODAY, TODAY.plusDays(100), true));
        records.save(record(1, first.id(), "BAN", 9000, TODAY, TODAY.plusDays(100), true));
        records.save(record(1, first.id(), "VBELT_CVT", 900, TODAY, TODAY, false));
        records.save(record(1, 999, "AKI", 900, TODAY, TODAY, true));
        records.save(record(1, second.id(), "OLI_MESIN", 9000, TODAY, TODAY.plusDays(100), true));

        reminders.evaluate();
        reminders.evaluate();
        assertEquals(3, sent.size());
        assertEquals(3, reminders.list(1).size());
        assertEquals(3, reminders.unreadCount(1));
        reminders.markAllRead(1);
        assertEquals(0, reminders.unreadCount(1));
    }

    @Test
    void parserPreviewAndSave() throws DomainException {
        Motorcycle bike = bike();
        ServiceParserUseCase parser = new ServiceParserUseCase(note -> List.of(
                new AiGeneratedServiceItem("X", 1, 1, 1, 1, ""),
                new AiGeneratedServiceItem("BUSI", 0, 0, 0, -5, ""),
                new AiGeneratedServiceItem("AKI", 900, 200, 3, 10, "")), garage, services, CLOCK);
        List<AiGeneratedServiceItem> preview = parser.parse(1, bike.id(), "ganti busi");
        assertEquals(2, preview.size());
        assertEquals(1000, preview.getFirst().serviceOdometer());
        assertEquals(0, preview.getFirst().cost());
        assertTrue(records.findAll().isEmpty());
        assertThrows(ValidationException.class, () -> parser.save(1, bike.id(),
                List.of(preview.getFirst(), new AiGeneratedServiceItem("X", 1, 1, 1, 1, ""))));
        assertTrue(records.findAll().isEmpty());
        parser.save(1, bike.id(), preview);
        assertEquals(2, records.findAll().size());

        ServiceParserUseCase empty = new ServiceParserUseCase(note -> List.of(), garage, services, CLOCK);
        assertThrows(ValidationException.class, () -> empty.parse(1, bike.id(), "x"));
    }

    @Test
    void advisorAndSampleData() throws DomainException {
        SampleDataUseCase samples = new SampleDataUseCase(garage, services, CLOCK);
        samples.seed(1);
        samples.seed(1);
        assertEquals(1, bikes.findAll().size());
        assertEquals(2, records.findAll().size());
        MechanicAdvisorUseCase advisor =
                new MechanicAdvisorUseCase(new InMemoryMechanicAdvisorAiService(), garage, services);
        assertEquals("getar", advisor.diagnose(1, bikes.findAll().getFirst().id(), "getar").analisisKerusakan());
    }
}
