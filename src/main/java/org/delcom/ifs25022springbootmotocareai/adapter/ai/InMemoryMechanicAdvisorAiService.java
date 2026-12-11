package org.delcom.ifs25022springbootmotocareai.adapter.ai;

import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.AiMechanicDiagnosis;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Motorcycle;
import org.delcom.ifs25022springbootmotocareai.domain.entity.ServiceRecord;
import org.delcom.ifs25022springbootmotocareai.domain.entity.SparePartRecommendation;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IMechanicAdvisorAiService;

public class InMemoryMechanicAdvisorAiService implements IMechanicAdvisorAiService {

    @Override
    public AiMechanicDiagnosis diagnose(Motorcycle motorcycle, List<ServiceRecord> history, String complaint) {
        SparePartRecommendation item = new SparePartRecommendation("Kampas Ganda", "Contoh untuk pengujian");
        return new AiMechanicDiagnosis("CVT", "SEDANG", complaint, item, List.of(item, item), List.of(item));
    }
}
