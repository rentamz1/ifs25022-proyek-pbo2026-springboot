package org.delcom.ifs25022springbootmotocareai.framework.auth;

import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.WrappedSession;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.delcom.ifs25022springbootmotocareai.domain.entity.User;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;

public final class AuthSession {

    private static final String COOKIE = "motocareai_uid";
    private static final String USER_KEY = "motocareai.userId";
    private static final String LOGGED_OUT_KEY = "motocareai.loggedOut";
    private static final int MAX_AGE = 7 * 24 * 60 * 60;

    private AuthSession() {
    }

    public static void login(User user) {
        VaadinSession vaadin = VaadinSession.getCurrent();
        vaadin.setAttribute(USER_KEY, user.id());
        vaadin.setAttribute(LOGGED_OUT_KEY, null);
        WrappedSession http = vaadin.getSession();
        http.setAttribute(USER_KEY, user.id());
        http.removeAttribute(LOGGED_OUT_KEY);
        writeCookie(user.id() + "." + sign(user), MAX_AGE);
    }

    /** Perbarui cookie setelah password diganti. */
    public static void refresh(User user) {
        writeCookie(user.id() + "." + sign(user), MAX_AGE);
    }

    public static void logout() {
        VaadinSession vaadin = VaadinSession.getCurrent();
        vaadin.setAttribute(USER_KEY, null);
        vaadin.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        WrappedSession http = vaadin.getSession();
        http.removeAttribute(USER_KEY);
        http.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        writeCookie("", 0);
    }

    public static Optional<User> currentUser(IUserRepository users) {
        VaadinSession vaadin = VaadinSession.getCurrent();
        VaadinRequest request = VaadinRequest.getCurrent();
        if (vaadin == null) {
            return Optional.empty();
        }
        WrappedSession http = vaadin.getSession();
        if (vaadin.getAttribute(LOGGED_OUT_KEY) != null || http.getAttribute(LOGGED_OUT_KEY) != null) {
            return Optional.empty();
        }
        if (vaadin.getAttribute(USER_KEY) instanceof Integer id) {
            return users.findById(id);
        }
        if (http.getAttribute(USER_KEY) instanceof Integer id) {
            vaadin.setAttribute(USER_KEY, id);
            return users.findById(id);
        }
        Optional<User> restored = fromCookie(request, users);
        restored.ifPresent(user -> {
            vaadin.setAttribute(USER_KEY, user.id());
            http.setAttribute(USER_KEY, user.id());
        });
        return restored;
    }

    private static Optional<User> fromCookie(VaadinRequest request, IUserRepository users) {
        Cookie[] cookies = request == null ? null : request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        for (Cookie cookie : cookies) {
            if (!COOKIE.equals(cookie.getName())) {
                continue;
            }
            String[] parts = cookie.getValue().split("\\.", 2);
            if (parts.length == 2 && parts[0].matches("\\d{1,9}")) {
                return users.findById(Integer.parseInt(parts[0])).filter(user -> MessageDigest.isEqual(
                        sign(user).getBytes(StandardCharsets.UTF_8),
                        parts[1].getBytes(StandardCharsets.UTF_8)));
            }
        }
        return Optional.empty();
    }

    private static String sign(User user) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(user.passwordHash().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] value = mac.doFinal(String.valueOf(user.id()).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Gagal menandatangani sesi", e);
        }
    }

    private static void writeCookie(String value, int maxAge) {
        VaadinResponse response = VaadinService.getCurrentResponse();
        VaadinRequest request = VaadinRequest.getCurrent();
        if (response == null || request == null) {
            return;
        }
        Cookie cookie = new Cookie(COOKIE, value);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(request.isSecure());
        cookie.setAttribute("SameSite", "Lax");
        cookie.setMaxAge(maxAge);
        response.addCookie(cookie);
    }
}
