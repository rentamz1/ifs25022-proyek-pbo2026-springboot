package org.delcom.ifs25022springbootmotocareai.adapter.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.delcom.ifs25022springbootmotocareai.domain.entity.AiGeneratedServiceItem;
import org.delcom.ifs25022springbootmotocareai.domain.entity.SparePart;
import org.delcom.ifs25022springbootmotocareai.domain.entity.SparePartCatalog;
import org.delcom.ifs25022springbootmotocareai.domain.exception.DomainException;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IServiceParserAiService;
import tools.jackson.databind.JsonNode;

public class OpenAiServiceParserAdapter implements IServiceParserAiService {

    private final OpenAiClient client;

    public OpenAiServiceParserAdapter(OpenAiClient client) {
        this.client = client;
    }

    @Override
    public List<AiGeneratedServiceItem> parse(String note) throws DomainException {
        String codes = SparePartCatalog.all().stream().map(SparePart::code).collect(Collectors.joining(", "));
        JsonNode root = client.completeJson("""
                Anda mengurai catatan bengkel motor berbahasa Indonesia. Kembalikan HANYA JSON array:
                [{"partCode":string,"serviceOdometer":int,"intervalKm":int,"intervalMonths":int,\
                "cost":int,"notes":string}]
                partCode harus salah satu dari: %s. Biaya dalam rupiah (65rb = 65000).
                Isi 0 bila nilai tidak disebut.""".formatted(codes), note);
        if (!root.isArray()) {
            throw new DomainException("Format jawaban AI tidak sesuai");
        }
        List<AiGeneratedServiceItem> items = new ArrayList<>();
        for (JsonNode node : root) {
            String code = node.path("partCode").asString("");
            if (SparePartCatalog.find(code).isPresent()) {
                items.add(new AiGeneratedServiceItem(code, node.path("serviceOdometer").asInt(0),
                        node.path("intervalKm").asInt(0), node.path("intervalMonths").asInt(0),
                        node.path("cost").asLong(0), node.path("notes").asString("")));
            }
        }
        return items;
    }
}
