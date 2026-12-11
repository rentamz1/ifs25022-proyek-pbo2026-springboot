package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25022springbootmotocareai.domain.exception.ValidationException;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;
import org.delcom.ifs25022springbootmotocareai.framework.auth.AuthSession;
import org.delcom.ifs25022springbootmotocareai.usecase.AuthUseCase;

@Route("register")
@PageTitle("Daftar | MotoCare AI")
public class RegisterView extends Main implements BeforeEnterObserver {

    private final transient IUserRepository users;

    public RegisterView(AuthUseCase auth, IUserRepository users) {
        this.users = users;
        addClassName("mc-auth");

        TextField username = new TextField("Username");
        username.setMaxLength(100);
        username.setHelperText("Harus unik");
        TextField fullName = new TextField("Nama lengkap");
        fullName.setMaxLength(200);
        fullName.setHelperText("Nama yang ditampilkan di aplikasi");
        PasswordField password = new PasswordField("Password");
        password.setHelperText("Minimal 8 karakter");

        ProgressBar progress = Ui.progress();
        Button submit = Ui.primary("Daftar");
        Ui.busyOnClick(submit, progress);
        submit.addClickListener(e -> {
            try {
                auth.register(username.getValue(), fullName.getValue(), password.getValue());
                Ui.success("Akun dibuat, silakan masuk");
                UI.getCurrent().navigate("login");
            } catch (ValidationException ex) {
                Ui.error(ex.getMessage());
            } finally {
                Ui.done(progress);
            }
        });

        add(new PageCard(null, new H1("Daftar Akun"), username, fullName, password, progress, submit,
                new Anchor("login", "Sudah punya akun? Masuk")));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users).isPresent()) {
            event.forwardTo("");
        }
    }
}
