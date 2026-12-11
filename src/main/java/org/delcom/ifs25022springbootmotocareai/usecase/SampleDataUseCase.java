package org.delcom.ifs25022springbootmotocareai.usecase;

import java.time.Clock;
import java.time.LocalDate;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Motorcycle;
import org.delcom.ifs25022springbootmotocareai.domain.entity.ServiceDraft;
import org.delcom.ifs25022springbootmotocareai.domain.exception.DomainException;

public class SampleDataUseCase {

    private final MotorcycleUseCase garage;
    private final ServiceRecordUseCase services;
    private final Clock clock;

    public SampleDataUseCase(MotorcycleUseCase garage, ServiceRecordUseCase services, Clock clock) {
        this.garage = garage;
        this.services = services;
        this.clock = clock;
    }

    public void seed(int userId) throws DomainException {
        if (!garage.list(userId, null).isEmpty()) {
            return;
        }
        LocalDate today = LocalDate.now(clock);
        Motorcycle bike = garage.add(userId, "Yamaha Aerox 155", "BB 1234 XX", today.getYear() - 1, 15200, null);
        services.create(userId, new ServiceDraft(bike.id(), "OLI_MESIN", 13000, 2500, 2,
                today.minusMonths(2), 65000, "Data contoh", null, true));
        services.create(userId, new ServiceDraft(bike.id(), "KAMPAS_REM_DEPAN", 15200, 12000, 12,
                today, 85000, "Data contoh", null, true));
    }
}
