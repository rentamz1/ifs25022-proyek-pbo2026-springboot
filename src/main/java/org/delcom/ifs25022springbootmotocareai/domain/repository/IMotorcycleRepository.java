package org.delcom.ifs25022springbootmotocareai.domain.repository;

import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Motorcycle;

public interface IMotorcycleRepository extends IRepository<Motorcycle, Integer> {
    List<Motorcycle> findByUserId(int userId);
}
