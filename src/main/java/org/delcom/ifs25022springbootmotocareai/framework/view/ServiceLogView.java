package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.delcom.ifs25022springbootmotocareai.adapter.presenter.MotoCarePresenter;
import org.delcom.ifs25022springbootmotocareai.adapter.storage.FileStorage;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;
import org.delcom.ifs25022springbootmotocareai.framework.auth.AuthSession;
import org.delcom.ifs25022springbootmotocareai.usecase.*;

@Route(value = "servis", layout = MainLayout.class)
@PageTitle("Logbook Servis | MotoCare AI")
public class ServiceLogView extends Div {

    public ServiceLogView(IUserRepository users, MotorcycleUseCase garage, ServiceRecordUseCase services,
                          ServiceParserUseCase parser, MotoCarePresenter presenter, FileStorage storage,
                          Clock clock) {
        addClassName("mc-page");
        AuthSession.currentUser(users).ifPresent(user -> {
            List<Motorcycle> bikes = garage.list(user.id(), null);
            Map<Integer, String> names = bikes.stream()
                    .collect(Collectors.toMap(Motorcycle::id, Motorcycle::name));

            TextField search = new TextField("Cari komponen");
            search.setValueChangeMode(ValueChangeMode.LAZY);
            Select<Motorcycle> bike = new Select<>();
            bike.setLabel("Motor");
            bike.setEmptySelectionAllowed(true);
            bike.setEmptySelectionCaption("Semua motor");
            bike.setItems(bikes);
            bike.setItemLabelGenerator(m -> m == null ? "Semua motor" : m.name());
            Select<Subsystem> subsystem = new Select<>();
            subsystem.setLabel("Subsistem");
            subsystem.setEmptySelectionAllowed(true);
            subsystem.setEmptySelectionCaption("Semua subsistem");
            subsystem.setItems(Subsystem.values());
            subsystem.setItemLabelGenerator(s -> s == null ? "Semua subsistem" : s.label());
            Select<SortOption> sort = new Select<>();
            sort.setLabel("Urutan");
            sort.setItems(SortOption.values());
            sort.setItemLabelGenerator(SortOption::label);
            sort.setValue(SortOption.NEWEST);

            Grid<ServiceRecord> grid = new Grid<>();
            Runnable refresh = () -> grid.setItems(services.list(user.id(),
                    bike.getValue() == null ? null : bike.getValue().id(),
                    subsystem.getValue(), search.getValue(), sort.getValue()));

            grid.addComponentColumn(r -> Ui.thumbnail(r.imagePath(), r.partName())).setHeader("Gambar");
            grid.addColumn(ServiceRecord::partName).setHeader("Komponen").setAutoWidth(true);
            grid.addColumn(r -> names.get(r.motorcycleId())).setHeader("Motor").setAutoWidth(true);
            grid.addColumn(r -> presenter.date(r.serviceDate())).setHeader("Tanggal").setAutoWidth(true);
            grid.addColumn(r -> presenter.km(r.serviceOdometer())).setHeader("Odometer").setAutoWidth(true);
            grid.addColumn(r -> presenter.money(r.cost())).setHeader("Biaya").setAutoWidth(true);
            grid.addComponentColumn(r -> {
                Div actions = ViewSupport.toolbar();
                actions.add(new Button("Edit", e -> ServiceFormDialog.open(user.id(), r,
                                garage.list(user.id(), null), services, storage, LocalDate.now(clock), refresh)),
                        new Button("Hapus", e -> ViewSupport.confirm("Hapus servis",
                                "Hapus catatan " + r.partName() + "?", "Hapus", () -> {
                                    services.delete(user.id(), r.id());
                                    refresh.run();
                                })));
                return actions;
            }).setHeader("Tindakan").setWidth("200px").setFlexGrow(0);

            search.addValueChangeListener(e -> refresh.run());
            bike.addValueChangeListener(e -> refresh.run());
            subsystem.addValueChangeListener(e -> refresh.run());
            sort.addValueChangeListener(e -> refresh.run());

            Button addButton = Ui.primary("Catat servis");
            addButton.addClickListener(e -> ServiceFormDialog.open(user.id(), null, bikes, services, storage,
                    LocalDate.now(clock), refresh));
            Button ai = new Button("Baca catatan (AI)",
                    e -> ServiceParserDialog.open(user.id(), bikes, parser, refresh));
            addButton.setEnabled(!bikes.isEmpty());
            ai.setEnabled(!bikes.isEmpty());

            Div toolbar = ViewSupport.toolbar();
            toolbar.add(search, bike, subsystem, sort, addButton, ai);
            add(new H1("Logbook Servis"), toolbar, GridStyles.wrap(grid, "Daftar catatan servis"));
            refresh.run();
        });
    }
}
