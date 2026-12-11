package org.delcom.ifs25022springbootmotocareai.adapter.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IRepository;

public abstract class InMemoryRepository<T> implements IRepository<T, Integer> {

    private final Map<Integer, T> data = new ConcurrentSkipListMap<>();
    private final AtomicInteger sequence = new AtomicInteger();

    protected abstract int idOf(T entity);

    protected abstract T withId(T entity, int id);

    @Override
    public T save(T entity) {
        T stored = idOf(entity) == 0 ? withId(entity, sequence.incrementAndGet()) : entity;
        data.put(idOf(stored), stored);
        return stored;
    }

    @Override
    public Optional<T> findById(Integer id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(data.values());
    }

    @Override
    public void deleteById(Integer id) {
        data.remove(id);
    }
}
