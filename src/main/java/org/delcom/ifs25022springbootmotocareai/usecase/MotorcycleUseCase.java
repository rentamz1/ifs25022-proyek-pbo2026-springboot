package org.delcom.ifs25022springbootmotocareai.usecase;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Motorcycle;
import org.delcom.ifs25022springbootmotocareai.domain.entity.ServiceRecord;
import org.delcom.ifs25022springbootmotocareai.domain.exception.EntityNotFoundException;
import org.delcom.ifs25022springbootmotocareai.domain.exception.ValidationException;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IMotorcycleRepository;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IServiceRecordRepository;

public class MotorcycleUseCase {

    private final IMotorcycleRepository motorcycles;
    private final IServiceRecordRepository records;
    private final Clock clock;

    public MotorcycleUseCase(IMotorcycleRepository motorcycles, IServiceRecordRepository records, Clock clock) {
        this.motorcycles = motorcycles;
        this.records = records;
        this.clock = clock;
    }

    public List<Motorcycle> list(int userId, String keyword) {
        String query = keyword == null ? "" : keyword.strip().toLowerCase(Locale.ROOT);
        return motorcycles.findByUserId(userId).stream()
                .filter(m -> (m.name() + " " + m.plateNumber()).toLowerCase(Locale.ROOT).contains(query))
                .sorted(Comparator.comparing(Motorcycle::createdAt).thenComparingInt(Motorcycle::id).reversed())
                .toList();
    }

    public Motorcycle get(int userId, int id) throws EntityNotFoundException {
        return motorcycles.findById(id).filter(m -> m.userId() == userId)
                .orElseThrow(() -> new EntityNotFoundException("Motor tidak ditemukan"));
    }

    public Motorcycle add(int userId, String name, String plate, int year, int odometer, String imagePath)
            throws ValidationException {
        return store(0, userId, name, plate, year, odometer, imagePath, LocalDateTime.now(clock));
    }

    public Motorcycle update(int userId, int id, String name, String plate, int year, int odometer,
                             String imagePath) throws EntityNotFoundException, ValidationException {
        Motorcycle old = get(userId, id);
        return store(id, userId, name, plate, year, odometer, imagePath, old.createdAt());
    }

    private Motorcycle store(int id, int userId, String name, String plate, int year, int odometer,
                             String imagePath, LocalDateTime createdAt) throws ValidationException {
        String cleanName = Validator.required(name, "Nama motor");
        String cleanPlate = Validator.required(plate, "Plat nomor").toUpperCase(Locale.ROOT);
        Validator.check(cleanName.length() <= 200, "Nama motor maksimal 200 karakter");
        Validator.check(cleanPlate.length() <= 20, "Plat nomor maksimal 20 karakter");
        Validator.check(year >= 1950 && year <= LocalDate.now(clock).getYear() + 1, "Tahun motor tidak valid");
        Validator.check(odometer >= 0, "Odometer tidak boleh negatif");
        return motorcycles.save(new Motorcycle(id, userId, cleanName, cleanPlate, year, odometer,
                imagePath, createdAt));
    }

    public Motorcycle updateOdometer(int userId, int id, int odometer)
            throws EntityNotFoundException, ValidationException {
        Motorcycle motorcycle = get(userId, id);
        Validator.check(odometer >= motorcycle.currentOdometer(),
                "Odometer baru tidak boleh lebih kecil dari " + motorcycle.currentOdometer() + " KM");
        return motorcycles.save(motorcycle.withOdometer(odometer));
    }

    public void delete(int userId, int id) throws EntityNotFoundException {
        get(userId, id);
        records.deleteByMotorcycleId(id);
        motorcycles.deleteById(id);
    }

    /** Rata-rata KM per hari dari servis pertama sampai terakhir; kosong bila data belum cukup. */
    public OptionalDouble kmPerDay(int userId, int id) throws EntityNotFoundException {
        get(userId, id);
        List<ServiceRecord> history = records.findByUserId(userId).stream()
                .filter(r -> r.motorcycleId() == id)
                .sorted(Comparator.comparing(ServiceRecord::serviceDate)
                        .thenComparingInt(ServiceRecord::serviceOdometer))
                .toList();
        if (history.size() < 2) {
            return OptionalDouble.empty();
        }
        ServiceRecord first = history.getFirst();
        ServiceRecord last = history.getLast();
        long days = ChronoUnit.DAYS.between(first.serviceDate(), last.serviceDate());
        int distance = last.serviceOdometer() - first.serviceOdometer();
        if (days <= 0 || distance <= 0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of((double) distance / days);
    }
}
