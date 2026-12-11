package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Nav;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import org.delcom.ifs25022springbootmotocareai.domain.entity.NotificationLog;
import org.delcom.ifs25022springbootmotocareai.domain.entity.User;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;
import org.delcom.ifs25022springbootmotocareai.framework.auth.AuthSession;
import org.delcom.ifs25022springbootmotocareai.framework.notification.NotificationBroadcaster;
import org.delcom.ifs25022springbootmotocareai.usecase.ReminderUseCase;

public class MainLayout extends AppLayout implements BeforeEnterObserver {

    private final transient IUserRepository users;
    private final transient ReminderUseCase reminders;
    private final transient NotificationBroadcaster broadcaster;
    private final transient User user;
    private final Main main = new Main();
    private final Span badge = new Span();
    private final Button bell = new Button(VaadinIcon.BELL.create());
    private transient Runnable unregister;

    public MainLayout(IUserRepository users, ReminderUseCase reminders, NotificationBroadcaster broadcaster) {
        this.users = users;
        this.reminders = reminders;
        this.broadcaster = broadcaster;
        this.user = AuthSession.currentUser(users).orElse(null);
        main.addClassName("mc-main");
        setContent(main);
        if (user != null) {
            buildHeader();
            buildNavigation();
        }
    }

    private void buildHeader() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Buka atau tutup menu");
        Span brand = new Span("MotoCare AI");
        brand.addClassName("mc-brand");

        badge.addClassName("mc-badge");
        bell.addClickListener(e -> openNotifications());
        refreshBadge();

        MenuBar menu = new MenuBar();
        Avatar avatar = new Avatar(user.fullName());
        if (user.photoPath() != null) {
            avatar.setImage(user.photoPath());
        }
        MenuItem account = menu.addItem(avatar);
        account.getElement().setAttribute("aria-label", "Menu akun");
        account.getSubMenu().addItem("Profil", e -> UI.getCurrent().navigate("profile"));
        account.getSubMenu().addItem("Keluar", e -> {
            AuthSession.logout();
            UI.getCurrent().getPage().setLocation("login");
        });

        Header header = new Header(toggle, brand, bell, badge, menu);
        header.addClassName("mc-header");
        addToNavbar(header);
    }

    private void buildNavigation() {
        SideNav nav = new SideNav();
        nav.addClassName("mc-side-nav");
        nav.addItem(new SideNavItem("Dashboard", "", VaadinIcon.DASHBOARD.create()),
                new SideNavItem("Garasi", "garasi", VaadinIcon.CAR.create()),
                new SideNavItem("Katalog", "katalog", VaadinIcon.GRID_BIG.create()),
                new SideNavItem("Logbook Servis", "servis", VaadinIcon.CLIPBOARD_TEXT.create()),
                new SideNavItem("Asisten Mekanik", "advisor", VaadinIcon.TOOLS.create()),
                new SideNavItem("Profil", "profile", VaadinIcon.USER.create()));
        if (user.isAdmin()) {
            nav.addItem(new SideNavItem("Pengguna", "users", VaadinIcon.USERS.create()),
                    new SideNavItem("Servis Pengguna", "user-services", VaadinIcon.RECORDS.create()));
        }
        Nav landmark = new Nav(nav);
        landmark.addClassName("mc-navigation");
        landmark.getElement().setAttribute("aria-label", "Menu utama");
        addToDrawer(landmark);
    }

    private void refreshBadge() {
        long unread = reminders.unreadCount(user.id());
        badge.setText(String.valueOf(unread));
        badge.setVisible(unread > 0);
        bell.setAriaLabel("Notifikasi, " + unread + " belum dibaca");
    }

    /** Panel notifikasi di sisi kanan layar (drawer). */
    private void openNotifications() {
        Dialog panel = Ui.dialog("Notifikasi");
        panel.setTop("0");
        panel.setLeft("max(0px, calc(100vw - 420px))");
        panel.setWidth("min(94vw, 420px)");
        panel.setHeight("100vh");
        Div list = new Div();
        for (NotificationLog log : reminders.list(user.id())) {
            Div item = new Div(new Span(log.title()), new Paragraph(log.message()));
            item.addClassName(log.read() ? "mc-note" : "mc-note-unread");
            list.add(item);
        }
        if (list.getChildren().findAny().isEmpty()) {
            list.add(new Paragraph("Belum ada notifikasi."));
        }
        panel.add(list);

        Button permission = new Button("Aktifkan notifikasi browser");
        permission.getElement().executeJs("""
                this.addEventListener('click', () => {
                  if ('Notification' in window) Notification.requestPermission();
                });
                """);
        Button read = Ui.primary("Tandai dibaca");
        read.addClickListener(e -> {
            reminders.markAllRead(user.id());
            refreshBadge();
            panel.close();
        });
        panel.getFooter().add(permission, read, new Button("Tutup", e -> panel.close()));
        panel.open();
    }

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);
        if (user == null) {
            return;
        }
        UI ui = event.getUI();
        unregister = broadcaster.register(user.id(), log -> ui.access(() -> {
            refreshBadge();
            Ui.success(log.title() + ": " + log.message());
            ui.getPage().executeJs("""
                    if ('Notification' in window && Notification.permission === 'granted') {
                      try { new Notification($0, { body: $1 }); } catch (e) { console.warn(e); }
                    }
                    """, log.title(), log.message());
        }));
    }

    @Override
    protected void onDetach(DetachEvent event) {
        if (unregister != null) {
            unregister.run();
        }
        super.onDetach(event);
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        main.getElement().removeAllChildren();
        if (content != null) {
            main.getElement().appendChild(content.getElement());
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users).isEmpty()) {
            event.forwardTo(LoginView.class);
        }
    }
}
