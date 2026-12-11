package org.delcom.ifs25022springbootmotocareai.adapter.repository;

import java.util.Optional;
import org.delcom.ifs25022springbootmotocareai.domain.entity.User;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;

public class InMemoryUserRepository extends InMemoryRepository<User> implements IUserRepository {

    @Override
    protected int idOf(User user) {
        return user.id();
    }

    @Override
    protected User withId(User u, int id) {
        return new User(id, u.username(), u.passwordHash(), u.fullName(), u.role(), u.photoPath());
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findAll().stream().filter(u -> u.username().equals(username)).findFirst();
    }
}
