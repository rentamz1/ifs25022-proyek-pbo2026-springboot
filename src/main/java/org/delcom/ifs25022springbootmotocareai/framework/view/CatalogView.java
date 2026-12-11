package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.delcom.ifs25022springbootmotocareai.adapter.presenter.MotoCarePresenter;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;
import org.delcom.ifs25022springbootmotocareai.framework.auth.AuthSession;
import org.delcom.ifs25022springbootmotocareai.usecase.MotorcycleUseCase;
import org.delcom.ifs25022springbootmotocareai.usecase.ServiceRecordUseCase;

@Route(value = "katalog", layout = MainLayout.class)
@PageTitle("Katalog Suku Cadang | MotoCare AI")
public class CatalogView extends Div {

    private final transient ServiceRecordUseCase services;
    private final transient MotoCarePresenter presenter;
    private final transient Clock clock;
    private final Div content = ViewSupport.cards();

    public CatalogView(IUserRepository users, MotorcycleUseCase garage, ServiceRecordUseCase services,
                       MotoCarePresenter presenter, Clock clock) {
        this.services = services;
        this.presenter = presenter;
        this.clock = clock;
        addClassName("mc-page");
        AuthSession.currentUser(users).ifPresent(user -> {
            List<Motorcycle> bikes = garage.list(user.id(), null);
            Select<Motorcycle> bike = new Select<>();
            bike.setLabel("Motor");
            bike.setItems(bikes);
            bike.setItemLabelGenerator(m -> m == null ? "" : m.name() + " · " + m.plateNumber());
            bike.addValueChangeListener(e -> refresh(user.id(), e.getValue()));
            add(new H1("Katalog Suku Cadang"), bike, content);
            if (bikes.isEmpty()) {
                refresh(user.id(), null);
            } else {
                bike.setValue(bikes.getFirst());
            }
        });
    }

    private void refresh(int userId, Motorcycle bike) {
        content.removeAll();
        List<ServiceRecord> active = services.activeRecords(userId);
        LocalDate today = LocalDate.now(clock);
        for (SparePart part : SparePartCatalog.all()) {
            PageCard card = new PageCard(part.name(), Ui.thumbnail(part.imagePath(), part.name()),
                    new Paragraph(part.subsystem().label()),
                    new Paragraph("Interval: " + presenter.km(part.intervalKm()) + " / "
                            + part.intervalMonths() + " bulan"));
            ServiceRecord last = bike == null ? null : active.stream()
                    .filter(r -> r.motorcycleId() == bike.id() && r.partCode().equals(part.code()))
                    .findFirst().orElse(null);
            if (last == null) {
                card.add(new Paragraph("Belum ada catatan servis."));
            } else {
                card.add(ViewSupport.status(last.status(bike.currentOdometer(), today)),
                        new Paragraph(presenter.usage(last, bike.currentOdometer(), today)),
                        new Paragraph(presenter.remaining(last, bike.currentOdometer(), today)));
            }
            content.add(card);
        }
    }
}
