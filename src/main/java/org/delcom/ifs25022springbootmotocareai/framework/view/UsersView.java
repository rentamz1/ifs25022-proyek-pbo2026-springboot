package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25022springbootmotocareai.domain.entity.User;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;
import org.delcom.ifs25022springbootmotocareai.framework.auth.AuthSession;
import org.delcom.ifs25022springbootmotocareai.usecase.UserUseCase;

@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | MotoCare AI")
public class UsersView extends Div implements BeforeEnterObserver {

    private final transient IUserRepository users;

    public UsersView(IUserRepository users, UserUseCase useCase) {
        this.users = users;
        addClassName("mc-page");
        AuthSession.currentUser(users).filter(User::isAdmin).ifPresent(admin -> ViewSupport.attempt(() -> {
            Grid<User> grid = new Grid<>();
            grid.addColumn(User::username).setHeader("Username").setSortable(true);
            grid.addColumn(User::fullName).setHeader("Nama lengkap").setSortable(true);
            grid.addColumn(u -> u.role().name()).setHeader("Peran");
            grid.setItems(useCase.listUsers(admin));
            add(new H1("Pengguna"), GridStyles.wrap(grid, "Daftar pengguna"));
        }));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users).filter(u -> !u.isAdmin()).isPresent()) {
            event.forwardTo("");
        }
    }
}
