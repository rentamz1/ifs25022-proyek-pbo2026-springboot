package org.delcom.ifs25022springbootmotocareai.usecase;

import org.delcom.ifs25022springbootmotocareai.domain.entity.AiMechanicDiagnosis;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Motorcycle;
import org.delcom.ifs25022springbootmotocareai.domain.entity.SortOption;
import org.delcom.ifs25022springbootmotocareai.domain.exception.DomainException;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IMechanicAdvisorAiService;

public class MechanicAdvisorUseCase {

    private final IMechanicAdvisorAiService ai;
    private final MotorcycleUseCase garage;
    private final ServiceRecordUseCase services;

    public MechanicAdvisorUseCase(IMechanicAdvisorAiService ai, MotorcycleUseCase garage,
                                  ServiceRecordUseCase services) {
        this.ai = ai;
        this.garage = garage;
        this.services = services;
    }

    public AiMechanicDiagnosis diagnose(int userId, int motorcycleId, String complaint) throws DomainException {
        Motorcycle motorcycle = garage.get(userId, motorcycleId);
        String text = Validator.required(complaint, "Keluhan");
        return ai.diagnose(motorcycle,
                services.list(userId, motorcycleId, null, null, SortOption.NEWEST).stream().limit(5).toList(),
                text);
    }
}
