package org.delcom.ifs25022springbootmotocareai.usecase;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.delcom.ifs25022springbootmotocareai.domain.exception.EntityNotFoundException;
import org.delcom.ifs25022springbootmotocareai.domain.exception.ValidationException;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IMotorcycleRepository;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IServiceRecordRepository;

public class ServiceRecordUseCase {

    private final IServiceRecordRepository records;
    private final IMotorcycleRepository motorcycles;
    private final MotorcycleUseCase garage;
    private final Clock clock;

    public ServiceRecordUseCase(IServiceRecordRepository records, IMotorcycleRepository motorcycles,
                                MotorcycleUseCase garage, Clock clock) {
        this.records = records;
        this.motorcycles = motorcycles;
        this.garage = garage;
        this.clock = clock;
    }

    /** motorcycleId dan subsystem boleh null (tanpa filter). */
    public List<ServiceRecord> list(int userId, Integer motorcycleId, Subsystem subsystem,
                                    String keyword, SortOption sort) {
        String query = keyword == null ? "" : keyword.strip().toLowerCase(Locale.ROOT);
        return records.findByUserId(userId).stream()
                .filter(r -> motorcycleId == null || r.motorcycleId() == motorcycleId)
                .filter(r -> subsystem == null || r.subsystem() == subsystem)
                .filter(r -> r.partName().toLowerCase(Locale.ROOT).contains(query))
                .sorted(sort.comparator())
                .toList();
    }

    public List<ServiceRecord> listForAdmin(User actor, int targetUserId) throws ValidationException {
        Validator.check(actor.isAdmin(), "Hanya admin yang boleh melihat servis pengguna lain");
        return list(targetUserId, null, null, null, SortOption.NEWEST);
    }

    public ServiceRecord get(int userId, int id) throws EntityNotFoundException {
        return records.findById(id).filter(r -> r.userId() == userId)
                .orElseThrow(() -> new EntityNotFoundException("Catatan servis tidak ditemukan"));
    }

    public ServiceRecord create(int userId, ServiceDraft draft)
            throws EntityNotFoundException, ValidationException {
        return store(0, userId, draft, LocalDateTime.now(clock));
    }

    public ServiceRecord update(int userId, int id, ServiceDraft draft)
            throws EntityNotFoundException, ValidationException {
        return store(id, userId, draft, get(userId, id).createdAt());
    }

    public void delete(int userId, int id) throws EntityNotFoundException {
        get(userId, id);
        records.deleteById(id);
    }

    SparePart validate(ServiceDraft draft) throws ValidationException {
        SparePart part = SparePartCatalog.find(draft.partCode())
                .orElseThrow(() -> new ValidationException("Komponen wajib dipilih dari katalog"));
        Validator.check(draft.serviceOdometer() >= 0, "Odometer servis tidak boleh negatif");
        Validator.check(draft.intervalKm() > 0, "Interval KM harus lebih dari 0");
        Validator.check(draft.intervalMonths() > 0, "Interval bulan harus lebih dari 0");
        Validator.check(draft.serviceDate() != null && !draft.serviceDate().isAfter(LocalDate.now(clock)),
                "Tanggal servis wajib diisi dan tidak boleh di masa depan");
        Validator.check(draft.cost() >= 0, "Biaya tidak boleh negatif");
        return part;
    }

    private ServiceRecord store(int id, int userId, ServiceDraft draft, LocalDateTime createdAt)
            throws EntityNotFoundException, ValidationException {
        Motorcycle motorcycle = garage.get(userId, draft.motorcycleId());
        SparePart part = validate(draft);
        ServiceRecord saved = records.save(new ServiceRecord(id, userId, motorcycle.id(), part.code(),
                part.name(), part.subsystem(), draft.serviceOdometer(), draft.intervalKm(),
                Math.addExact(draft.serviceOdometer(), draft.intervalKm()), draft.intervalMonths(),
                draft.serviceDate(), draft.serviceDate().plusMonths(draft.intervalMonths()),
                draft.cost(), draft.notes(), draft.imagePath(), draft.reminderEnabled(), createdAt));
        if (draft.serviceOdometer() > motorcycle.currentOdometer()) {
            motorcycles.save(motorcycle.withOdometer(draft.serviceOdometer()));
        }
        return saved;
    }

    /** Memulai siklus baru pada odometer saat ini. Biaya 0 dan dapat diedit. */
    public ServiceRecord markReplaced(int userId, int recordId)
            throws EntityNotFoundException, ValidationException {
        ServiceRecord old = get(userId, recordId);
        Motorcycle motorcycle = garage.get(userId, old.motorcycleId());
        return create(userId, new ServiceDraft(old.motorcycleId(), old.partCode(),
                motorcycle.currentOdometer(), old.intervalKm(), old.intervalMonths(),
                LocalDate.now(clock), 0, "Penggantian rutin", null, old.reminderEnabled()));
    }

    public List<ServiceRecord> activeRecords(int userId) {
        return ServiceRecord.latestPerPart(records.findByUserId(userId));
    }

    public long totalCost(int userId) {
        return records.findByUserId(userId).stream().mapToLong(ServiceRecord::cost).sum();
    }

    public HealthStatus status(ServiceRecord item) throws EntityNotFoundException {
        Motorcycle motorcycle = garage.get(item.userId(), item.motorcycleId());
        return item.status(motorcycle.currentOdometer(), LocalDate.now(clock));
    }

    public Map<HealthStatus, Long> countByStatus(int userId, Subsystem subsystem)
            throws EntityNotFoundException {
        Map<HealthStatus, Long> result = new EnumMap<>(HealthStatus.class);
        for (HealthStatus value : HealthStatus.values()) {
            result.put(value, 0L);
        }
        for (ServiceRecord item : activeRecords(userId)) {
            if (subsystem == null || item.subsystem() == subsystem) {
                result.merge(status(item), 1L, Long::sum);
            }
        }
        return result;
    }

    /** Tanggal paling awal antara batas waktu dan perkiraan batas KM. */
    public LocalDate projectedDueDate(ServiceRecord item) throws EntityNotFoundException {
        Motorcycle motorcycle = garage.get(item.userId(), item.motorcycleId());
        LocalDate today = LocalDate.now(clock);
        long remainingKm = item.remainingKm(motorcycle.currentOdometer());
        LocalDate byKm = item.nextDueDate();
        OptionalDouble daily = garage.kmPerDay(item.userId(), motorcycle.id());
        if (remainingKm <= 0) {
            byKm = today;
        } else if (daily.isPresent()) {
            byKm = today.plusDays((long) Math.ceil(remainingKm / daily.getAsDouble()));
        }
        return byKm.isBefore(item.nextDueDate()) ? byKm : item.nextDueDate();
    }

    /** "Bulan Ini" juga memuat komponen yang sudah lewat batas. */
    public List<ServiceRecord> schedule(int userId, ScheduleFilter filter) throws EntityNotFoundException {
        YearMonth current = YearMonth.now(clock);
        List<ServiceRecord> sorted = activeRecords(userId).stream()
                .sorted(SortOption.NEAREST_DUE.comparator()).toList();
        if (filter == ScheduleFilter.ALL) {
            return sorted;
        }
        List<ServiceRecord> result = new ArrayList<>();
        for (ServiceRecord item : sorted) {
            YearMonth due = YearMonth.from(projectedDueDate(item));
            boolean matches = filter == ScheduleFilter.THIS_MONTH
                    ? !due.isAfter(current)
                    : due.equals(current.plusMonths(1));
            if (matches) {
                result.add(item);
            }
        }
        return result;
    }
}
