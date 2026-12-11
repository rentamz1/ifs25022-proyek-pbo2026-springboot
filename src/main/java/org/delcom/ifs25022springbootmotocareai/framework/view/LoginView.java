package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Paragraph;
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

@Route("login")
@PageTitle("Masuk | MotoCare AI")
public class LoginView extends Main implements BeforeEnterObserver {

    private final transient IUserRepository users;

    public LoginView(AuthUseCase auth, IUserRepository users) {
        this.users = users;
        addClassName("mc-auth");

        TextField username = new TextField("Username");
        username.setHelperText("Username yang Anda daftarkan");
        username.getElement().executeJs("this.inputElement.id = 'login-username'");
        PasswordField password = new PasswordField("Password");
        password.getElement().executeJs("this.inputElement.id = 'login-password'");

        ProgressBar progress = Ui.progress();
        Button submit = Ui.primary("Masuk");
        submit.setId("login-submit");
        submit.addClickShortcut(Key.ENTER);
        Ui.busyOnClick(submit, progress);
        submit.addClickListener(e -> {
            try {
                AuthSession.login(auth.login(username.getValue(), password.getValue()));
                UI.getCurrent().navigate("");
            } catch (ValidationException ex) {
                Ui.error(ex.getMessage());
            } finally {
                Ui.done(progress);
            }
        });

        add(new PageCard(null, new H1("MotoCare AI"), new Paragraph("Masuk ke garasi Anda."),
                username, password, progress, submit,
                new Anchor("register", "Belum punya akun? Daftar")));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users).isPresent()) {
            event.forwardTo("");
        }
    }
}
