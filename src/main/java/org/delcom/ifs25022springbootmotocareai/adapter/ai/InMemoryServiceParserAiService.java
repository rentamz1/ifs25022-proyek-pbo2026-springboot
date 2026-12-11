package org.delcom.ifs25022springbootmotocareai.adapter.ai;

import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.AiGeneratedServiceItem;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IServiceParserAiService;

public class InMemoryServiceParserAiService implements IServiceParserAiService {

    @Override
    public List<AiGeneratedServiceItem> parse(String note) {
        return List.of(new AiGeneratedServiceItem("OLI_MESIN", 0, 0, 0, 65000, note));
    }
}
