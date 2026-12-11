package org.delcom.ifs25022springbootmotocareai.usecase;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.delcom.ifs25022springbootmotocareai.domain.exception.DomainException;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IServiceParserAiService;

public class ServiceParserUseCase {

    private final IServiceParserAiService ai;
    private final MotorcycleUseCase garage;
    private final ServiceRecordUseCase services;
    private final Clock clock;

    public ServiceParserUseCase(IServiceParserAiService ai, MotorcycleUseCase garage,
                                ServiceRecordUseCase services, Clock clock) {
        this.ai = ai;
        this.garage = garage;
        this.services = services;
        this.clock = clock;
    }

    /** Hanya menghasilkan preview; belum menyimpan apa pun. */
    public List<AiGeneratedServiceItem> parse(int userId, int motorcycleId, String note) throws DomainException {
        Motorcycle motorcycle = garage.get(userId, motorcycleId);
        List<AiGeneratedServiceItem> result = new ArrayList<>();
        for (AiGeneratedServiceItem item : ai.parse(Validator.required(note, "Catatan bengkel"))) {
            SparePart part = SparePartCatalog.find(item.partCode()).orElse(null);
            if (part != null) {
                result.add(new AiGeneratedServiceItem(part.code(),
                        item.serviceOdometer() > 0 ? item.serviceOdometer() : motorcycle.currentOdometer(),
                        item.intervalKm() > 0 ? item.intervalKm() : part.intervalKm(),
                        item.intervalMonths() > 0 ? item.intervalMonths() : part.intervalMonths(),
                        Math.max(0, item.cost()), item.notes()));
            }
        }
        Validator.check(!result.isEmpty(), "AI tidak menemukan komponen yang dikenali");
        return result;
    }

    public void save(int userId, int motorcycleId, List<AiGeneratedServiceItem> items) throws DomainException {
        garage.get(userId, motorcycleId);
        List<ServiceDraft> drafts = new ArrayList<>();
        for (AiGeneratedServiceItem item : items) {
            ServiceDraft draft = new ServiceDraft(motorcycleId, item.partCode(), item.serviceOdometer(),
                    item.intervalKm(), item.intervalMonths(), LocalDate.now(clock), item.cost(),
                    item.notes(), null, true);
            services.validate(draft);
            drafts.add(draft);
        }
        for (ServiceDraft draft : drafts) {
            services.create(userId, draft);
        }
    }
}
