package org.delcom.ifs25022springbootmotocareai.domain.repository;

import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.AiGeneratedServiceItem;
import org.delcom.ifs25022springbootmotocareai.domain.exception.DomainException;

public interface IServiceParserAiService {
    List<AiGeneratedServiceItem> parse(String note) throws DomainException;
}
