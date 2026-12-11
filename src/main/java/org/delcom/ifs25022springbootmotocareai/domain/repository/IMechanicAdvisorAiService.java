package org.delcom.ifs25022springbootmotocareai.domain.repository;

import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.AiMechanicDiagnosis;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Motorcycle;
import org.delcom.ifs25022springbootmotocareai.domain.entity.ServiceRecord;
import org.delcom.ifs25022springbootmotocareai.domain.exception.DomainException;

public interface IMechanicAdvisorAiService {
    AiMechanicDiagnosis diagnose(Motorcycle motorcycle, List<ServiceRecord> history, String complaint)
            throws DomainException;
}
