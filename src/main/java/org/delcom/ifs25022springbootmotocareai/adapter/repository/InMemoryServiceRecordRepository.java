package org.delcom.ifs25022springbootmotocareai.adapter.repository;

import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.ServiceRecord;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IServiceRecordRepository;

public class InMemoryServiceRecordRepository extends InMemoryRepository<ServiceRecord>
        implements IServiceRecordRepository {

    @Override
    protected int idOf(ServiceRecord r) {
        return r.id();
    }

    @Override
    protected ServiceRecord withId(ServiceRecord r, int id) {
        return new ServiceRecord(id, r.userId(), r.motorcycleId(), r.partCode(), r.partName(), r.subsystem(),
                r.serviceOdometer(), r.intervalKm(), r.nextDueOdometer(), r.intervalMonths(), r.serviceDate(),
                r.nextDueDate(), r.cost(), r.notes(), r.imagePath(), r.reminderEnabled(), r.createdAt());
    }

    @Override
    public List<ServiceRecord> findByUserId(int userId) {
        return findAll().stream().filter(r -> r.userId() == userId).toList();
    }

    @Override
    public void deleteByMotorcycleId(int motorcycleId) {
        findAll().stream().filter(r -> r.motorcycleId() == motorcycleId).forEach(r -> deleteById(r.id()));
    }
}
