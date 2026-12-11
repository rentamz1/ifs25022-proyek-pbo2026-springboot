package org.delcom.ifs25022springbootmotocareai;

import static com.github.mvysny.kaributesting.v10.LocatorJ._get;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import org.delcom.ifs25022springbootmotocareai.adapter.repository.InMemoryUserRepository;
import org.delcom.ifs25022springbootmotocareai.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25022springbootmotocareai.framework.view.LoginView;
import org.delcom.ifs25022springbootmotocareai.usecase.AuthUseCase;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

class AppTest {

    @Test
    void mainStartsSpring() {
        assertNotNull(new App());
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            App.main(new String[0]);
            spring.verify(() -> SpringApplication.run(App.class, new String[0]));
        }
    }

    @Test
    void loginViewHasAutomationId() {
        MockVaadin.setup();
        try {
            InMemoryUserRepository users = new InMemoryUserRepository();
            UI.getCurrent().add(new LoginView(new AuthUseCase(users, new BCryptPasswordHasher()), users));
            assertEquals("Masuk", _get(Button.class, spec -> spec.withId("login-submit")).getText());
        } finally {
            MockVaadin.tearDown();
        }
    }
}
