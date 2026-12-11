package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25022springbootmotocareai.adapter.storage.FileStorage;
import org.delcom.ifs25022springbootmotocareai.domain.exception.DomainException;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;
import org.delcom.ifs25022springbootmotocareai.framework.auth.AuthSession;
import org.delcom.ifs25022springbootmotocareai.usecase.UserUseCase;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | MotoCare AI")
public class ProfileView extends Div {

    public ProfileView(IUserRepository users, UserUseCase useCase, FileStorage storage) {
        addClassName("mc-page");
        AuthSession.currentUser(users).ifPresent(user -> {
            TextField fullName = new TextField("Nama lengkap");
            fullName.setMaxLength(200);
            fullName.setValue(user.fullName());
            PasswordField password = new PasswordField("Password baru");
            password.setHelperText("Kosongkan jika tidak diganti; minimal 8 karakter");

            ProgressBar progress = Ui.progress();
            Button save = Ui.primary("Simpan profil");
            Ui.busyOnClick(save, progress);
            save.addClickListener(e -> {
                try {
                    AuthSession.refresh(useCase.updateProfile(user.id(), fullName.getValue(),
                            password.getValue()));
                    password.clear();
                    Ui.success("Profil disimpan");
                } catch (DomainException ex) {
                    Ui.error(ex.getMessage());
                } finally {
                    Ui.done(progress);
                }
            });

            add(new H1("Profil"),
                    new PageCard("Data akun", fullName, password, progress, save),
                    new PageCard("Foto profil", Ui.imageUpload(storage, path -> {
                        try {
                            useCase.updatePhoto(user.id(), path);
                            UI.getCurrent().getPage().reload();
                        } catch (DomainException ex) {
                            Ui.error(ex.getMessage());
                        }
                    })));
        });
    }
}
