package org.delcom.ifs25022springbootmotocareai.usecase;

import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.User;
import org.delcom.ifs25022springbootmotocareai.domain.exception.EntityNotFoundException;
import org.delcom.ifs25022springbootmotocareai.domain.exception.ValidationException;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IPasswordHasher;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;

public class UserUseCase {

    private final IUserRepository users;
    private final IPasswordHasher hasher;

    public UserUseCase(IUserRepository users, IPasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public List<User> listUsers(User actor) throws ValidationException {
        Validator.check(actor.isAdmin(), "Hanya admin yang boleh melihat daftar pengguna");
        return users.findAll();
    }

    public User getUser(int id) throws EntityNotFoundException {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan"));
    }

    public User updateProfile(int id, String fullName, String newPassword)
            throws EntityNotFoundException, ValidationException {
        User user = getUser(id);
        String name = Validator.required(fullName, "Nama lengkap");
        String hash = user.passwordHash();
        if (newPassword != null && !newPassword.isEmpty()) {
            Validator.password(newPassword);
            hash = hasher.hash(newPassword);
        }
        return users.save(new User(id, user.username(), hash, name, user.role(), user.photoPath()));
    }

    public User updatePhoto(int id, String photoPath) throws EntityNotFoundException {
        User user = getUser(id);
        return users.save(new User(id, user.username(), user.passwordHash(), user.fullName(),
                user.role(), photoPath));
    }
}
