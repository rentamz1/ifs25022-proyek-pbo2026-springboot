package org.delcom.ifs25022springbootmotocareai.domain.repository;

import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.ServiceRecord;

public interface IServiceRecordRepository extends IRepository<ServiceRecord, Integer> {
    List<ServiceRecord> findByUserId(int userId);

    void deleteByMotorcycleId(int motorcycleId);
}
