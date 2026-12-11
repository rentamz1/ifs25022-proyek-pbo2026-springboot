package org.delcom.ifs25022springbootmotocareai.adapter.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.delcom.ifs25022springbootmotocareai.domain.entity.AiMechanicDiagnosis;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Motorcycle;
import org.delcom.ifs25022springbootmotocareai.domain.entity.ServiceRecord;
import org.delcom.ifs25022springbootmotocareai.domain.entity.SparePartRecommendation;
import org.delcom.ifs25022springbootmotocareai.domain.exception.DomainException;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IMechanicAdvisorAiService;
import tools.jackson.databind.JsonNode;

public class OpenAiMechanicAdvisorAdapter implements IMechanicAdvisorAiService {

    private static final String SYSTEM_PROMPT = """
            Anda penasihat mekanik sepeda motor. Jawab dalam Bahasa Indonesia, HANYA objek JSON:
            {"komponenTerkait":string,"tingkatUrgensi":"RENDAH|SEDANG|TINGGI","analisisKerusakan":string,
            "bestPickSparepart":{"name":string,"reason":string},
            "alternatifSparepart":[{"name":string,"reason":string},{"name":string,"reason":string}],
            "rekomendasiAlatAksesori":[{"name":string,"reason":string}]}
            Jangan menyertakan tautan atau URL.""";

    private final OpenAiClient client;

    public OpenAiMechanicAdvisorAdapter(OpenAiClient client) {
        this.client = client;
    }

    @Override
    public AiMechanicDiagnosis diagnose(Motorcycle motorcycle, List<ServiceRecord> history, String complaint)
            throws DomainException {
        String log = history.stream()
                .map(r -> r.serviceDate() + " " + r.partName() + " di " + r.serviceOdometer() + " KM")
                .collect(Collectors.joining("; "));
        JsonNode root = client.completeJson(SYSTEM_PROMPT, "Motor: %s (%d), odometer %d KM. Riwayat: %s. Keluhan: %s"
                .formatted(motorcycle.name(), motorcycle.year(), motorcycle.currentOdometer(), log, complaint));
        String analysis = root.path("analisisKerusakan").asString("");
        List<SparePartRecommendation> best = recommendations(List.of(root.path("bestPickSparepart")));
        List<SparePartRecommendation> alternatives = recommendations(root.path("alternatifSparepart"));
        if (analysis.isBlank() || best.isEmpty() || alternatives.size() < 2) {
            throw new DomainException("Jawaban AI tidak lengkap, silakan coba lagi");
        }
        return new AiMechanicDiagnosis(root.path("komponenTerkait").asString(""),
                root.path("tingkatUrgensi").asString("SEDANG"), analysis, best.getFirst(),
                List.copyOf(alternatives.subList(0, 2)),
                recommendations(root.path("rekomendasiAlatAksesori")));
    }

    private static List<SparePartRecommendation> recommendations(Iterable<JsonNode> nodes) {
        List<SparePartRecommendation> result = new ArrayList<>();
        for (JsonNode node : nodes) {
            String name = node.path("name").asString("");
            if (!name.isBlank()) {
                result.add(new SparePartRecommendation(name, node.path("reason").asString("")));
            }
        }
        return result;
    }
}
