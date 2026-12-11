package org.delcom.ifs25022springbootmotocareai.usecase;

import org.delcom.ifs25022springbootmotocareai.domain.entity.Role;
import org.delcom.ifs25022springbootmotocareai.domain.entity.User;
import org.delcom.ifs25022springbootmotocareai.domain.exception.ValidationException;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IPasswordHasher;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;

public class AuthUseCase {

    private final IUserRepository users;
    private final IPasswordHasher hasher;

    public AuthUseCase(IUserRepository users, IPasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public User register(String username, String fullName, String password) throws ValidationException {
        String name = Validator.required(username, "Username");
        String full = Validator.required(fullName, "Nama lengkap");
        Validator.password(password);
        Validator.check(users.findByUsername(name).isEmpty(), "Username sudah digunakan");
        return users.save(new User(0, name, hasher.hash(password), full, Role.USER, null));
    }

    public User login(String username, String password) throws ValidationException {
        String name = Validator.required(username, "Username");
        Validator.required(password, "Password");
        User user = users.findByUsername(name).orElse(null);
        Validator.check(user != null && hasher.matches(password, user.passwordHash()),
                "Username atau password salah");
        return user;
    }

    public User ensureRootAdmin(String username, String password) {
        return users.findByUsername(username).orElseGet(() -> users.save(
                new User(0, username, hasher.hash(password), "Administrator", Role.ADMIN, null)));
    }
}
