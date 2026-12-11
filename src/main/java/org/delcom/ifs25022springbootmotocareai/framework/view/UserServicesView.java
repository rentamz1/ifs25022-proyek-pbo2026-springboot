package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.HashMap;
import java.util.Map;
import org.delcom.ifs25022springbootmotocareai.adapter.presenter.MotoCarePresenter;
import org.delcom.ifs25022springbootmotocareai.domain.entity.ServiceRecord;
import org.delcom.ifs25022springbootmotocareai.domain.entity.User;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;
import org.delcom.ifs25022springbootmotocareai.framework.auth.AuthSession;
import org.delcom.ifs25022springbootmotocareai.usecase.MotorcycleUseCase;
import org.delcom.ifs25022springbootmotocareai.usecase.ServiceRecordUseCase;
import org.delcom.ifs25022springbootmotocareai.usecase.UserUseCase;

@Route(value = "user-services", layout = MainLayout.class)
@PageTitle("Servis Pengguna | MotoCare AI")
public class UserServicesView extends Div implements BeforeEnterObserver {

    private final transient IUserRepository users;

    public UserServicesView(IUserRepository users, UserUseCase userUseCase, MotorcycleUseCase garage,
                            ServiceRecordUseCase services, MotoCarePresenter presenter) {
        this.users = users;
        addClassName("mc-page");
        AuthSession.currentUser(users).filter(User::isAdmin).ifPresent(admin -> ViewSupport.attempt(() -> {
            Map<Integer, String> names = new HashMap<>();
            Grid<ServiceRecord> grid = new Grid<>();
            grid.addComponentColumn(r -> Ui.thumbnail(r.imagePath(), r.partName())).setHeader("Gambar");
            grid.addColumn(ServiceRecord::partName).setHeader("Komponen").setAutoWidth(true);
            grid.addColumn(r -> names.get(r.motorcycleId())).setHeader("Motor").setAutoWidth(true);
            grid.addColumn(r -> presenter.date(r.serviceDate())).setHeader("Tanggal").setAutoWidth(true);
            grid.addColumn(r -> presenter.money(r.cost())).setHeader("Biaya").setAutoWidth(true);

            Select<User> target = new Select<>();
            target.setLabel("Pengguna");
            target.setItems(userUseCase.listUsers(admin));
            target.setItemLabelGenerator(u -> u == null ? "" : u.fullName() + " (" + u.username() + ")");
            target.addValueChangeListener(e -> ViewSupport.attempt(() -> {
                names.clear();
                garage.list(e.getValue().id(), null).forEach(m -> names.put(m.id(), m.name()));
                grid.setItems(services.listForAdmin(admin, e.getValue().id()));
            }));
            add(new H1("Servis Pengguna (hanya baca)"), target,
                    GridStyles.wrap(grid, "Catatan servis pengguna"));
        }));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users).filter(u -> !u.isAdmin()).isPresent()) {
            event.forwardTo("");
        }
    }
}
