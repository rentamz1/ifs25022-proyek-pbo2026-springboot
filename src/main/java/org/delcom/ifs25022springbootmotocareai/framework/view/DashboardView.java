package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;
import org.delcom.ifs25022springbootmotocareai.adapter.presenter.MotoCarePresenter;
import org.delcom.ifs25022springbootmotocareai.adapter.presenter.SystemHealthDonutSvg;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.delcom.ifs25022springbootmotocareai.domain.exception.EntityNotFoundException;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;
import org.delcom.ifs25022springbootmotocareai.framework.auth.AuthSession;
import org.delcom.ifs25022springbootmotocareai.usecase.MotorcycleUseCase;
import org.delcom.ifs25022springbootmotocareai.usecase.ServiceRecordUseCase;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Dashboard | MotoCare AI")
public class DashboardView extends Div {

    private final transient MotorcycleUseCase garage;
    private final transient ServiceRecordUseCase services;
    private final transient MotoCarePresenter presenter;
    private final transient SystemHealthDonutSvg donut;
    private final transient Clock clock;
    private transient User user;
    private transient Subsystem subsystem;
    private transient Map<Integer, Motorcycle> bikes = Map.of();

    private final Div summary = ViewSupport.cards();
    private final Div chart = new Div();
    private final Div legend = ViewSupport.toolbar();
    private final Div pills = ViewSupport.toolbar();
    private final Select<ScheduleFilter> period = new Select<>();
    private final Grid<ServiceRecord> grid = new Grid<>();

    public DashboardView(IUserRepository users, MotorcycleUseCase garage, ServiceRecordUseCase services,
                         MotoCarePresenter presenter, SystemHealthDonutSvg donut, Clock clock) {
        this.garage = garage;
        this.services = services;
        this.presenter = presenter;
        this.donut = donut;
        this.clock = clock;
        addClassName("mc-page");
        AuthSession.currentUser(users).ifPresent(current -> {
            user = current;
            build();
        });
    }

    private void build() {
        period.setLabel("Periode jadwal");
        period.setItems(ScheduleFilter.values());
        period.setItemLabelGenerator(ScheduleFilter::label);
        period.setValue(ScheduleFilter.THIS_MONTH);
        period.addValueChangeListener(e -> refresh());
        chart.addClassName("mc-health-chart");
        legend.addClassName("mc-health-legend");
        pills.addClassName("mc-health-filters");

        grid.addComponentColumn(r -> Ui.thumbnail(r.imagePath(), r.partName())).setHeader("Gambar");
        grid.addColumn(r -> r.partName() + " (" + bikes.get(r.motorcycleId()).name() + ")")
                .setHeader("Komponen").setAutoWidth(true);
        grid.addColumn(r -> presenter.usage(r, odometer(r), LocalDate.now(clock)))
                .setHeader("Umur pakai").setAutoWidth(true);
        grid.addColumn(r -> presenter.date(r.nextDueDate()) + " / " + presenter.km(r.nextDueOdometer()))
                .setHeader("Jatuh tempo").setAutoWidth(true);
        grid.addColumn(this::projected).setHeader("Perkiraan (rata-rata harian)").setAutoWidth(true);
        grid.addComponentColumn(r -> ViewSupport.status(r.status(odometer(r), LocalDate.now(clock))))
                .setHeader("Status").setAutoWidth(true);
        grid.addComponentColumn(r -> new Button("Catat Sudah Diganti", e -> ViewSupport.confirm(
                "Catat penggantian", r.partName() + " akan dicatat diganti hari ini pada "
                        + presenter.km(odometer(r)) + ". Biaya dapat diisi lewat Logbook Servis.",
                "Catat", () -> {
                    services.markReplaced(user.id(), r.id());
                    Ui.success("Siklus penggantian diperbarui");
                    refresh();
                }))).setHeader("Tindakan").setAutoWidth(true);

        chart.setWidth("min(100%, 240px)");
        chart.getStyle().set("align-self", "center");
        Span eyebrow = new Span("MOTOR TERAWAT, PERJALANAN LEBIH TENANG");
        eyebrow.addClassName("mc-eyebrow");
        Div heading = new Div(eyebrow, new H1("Dashboard"),
                new Paragraph("Pantau kondisi komponen, jadwal servis, dan biaya kendaraan Anda dalam satu tempat."));
        heading.addClassName("mc-page-heading");
        PageCard health = new PageCard("Kondisi komponen", pills, chart, legend);
        health.addClassName("mc-health-card");
        add(heading, summary, health,
                new PageCard("Jadwal penggantian", period, GridStyles.wrap(grid, "Jadwal penggantian")));
        refresh();
    }

    private int odometer(ServiceRecord record) {
        return bikes.get(record.motorcycleId()).currentOdometer();
    }

    private String projected(ServiceRecord record) {
        try {
            return presenter.date(services.projectedDueDate(record));
        } catch (EntityNotFoundException e) {
            return "-";
        }
    }

    private void refresh() {
        bikes = garage.list(user.id(), null).stream().collect(Collectors.toMap(Motorcycle::id, m -> m));
        ViewSupport.attempt(() -> {
            Map<HealthStatus, Long> all = services.countByStatus(user.id(), null);
            summary.removeAll();
            summary.add(card("Total Motor", String.valueOf(bikes.size())),
                    card("Total Biaya Servis", presenter.money(services.totalCost(user.id()))),
                    card("Komponen Segera Ganti", String.valueOf(all.get(HealthStatus.SEGERA_GANTI))),
                    card("Komponen Lewat Batas", String.valueOf(all.get(HealthStatus.LEWAT_BATAS))));

            Map<HealthStatus, Long> filtered = services.countByStatus(user.id(), subsystem);
            long total = filtered.values().stream().mapToLong(Long::longValue).sum();
            // SVG dibuat sepenuhnya oleh server dari angka dan label tetap.
            chart.getElement().setProperty("innerHTML", donut.render(filtered));
            legend.removeAll();
            filtered.forEach((status, count) -> {
                Span item = ViewSupport.status(status);
                item.setText(status.label() + ": " + (total == 0 ? 0 : Math.round(count * 100.0 / total)) + "%");
                legend.add(item);
            });
            refreshPills();
            grid.setItems(services.schedule(user.id(), period.getValue()));
        });
    }

    private void refreshPills() {
        pills.removeAll();
        pills.add(pill("Semua", null));
        for (Subsystem item : Subsystem.values()) {
            pills.add(pill(item.label(), item));
        }
    }

    private Button pill(String label, Subsystem value) {
        Button button = new Button(label, e -> {
            subsystem = value;
            refresh();
        });
        if (subsystem == value) {
            button.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        }
        button.getElement().setAttribute("aria-pressed", String.valueOf(subsystem == value));
        return button;
    }

    private PageCard card(String title, String value) {
        Span number = new Span(value);
        number.addClassName("mc-value");
        return new PageCard(title, number);
    }
}
