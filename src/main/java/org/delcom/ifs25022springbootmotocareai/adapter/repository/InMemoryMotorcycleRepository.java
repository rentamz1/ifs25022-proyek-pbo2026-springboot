package org.delcom.ifs25022springbootmotocareai.adapter.repository;

import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Motorcycle;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IMotorcycleRepository;

public class InMemoryMotorcycleRepository extends InMemoryRepository<Motorcycle>
        implements IMotorcycleRepository {

    @Override
    protected int idOf(Motorcycle m) {
        return m.id();
    }

    @Override
    protected Motorcycle withId(Motorcycle m, int id) {
        return new Motorcycle(id, m.userId(), m.name(), m.plateNumber(), m.year(), m.currentOdometer(),
                m.imagePath(), m.createdAt());
    }

    @Override
    public List<Motorcycle> findByUserId(int userId) {
        return findAll().stream().filter(m -> m.userId() == userId).toList();
    }
}
