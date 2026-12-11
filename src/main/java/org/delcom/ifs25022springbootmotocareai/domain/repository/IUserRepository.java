package org.delcom.ifs25022springbootmotocareai.domain.repository;

import java.util.Optional;
import org.delcom.ifs25022springbootmotocareai.domain.entity.User;

public interface IUserRepository extends IRepository<User, Integer> {
    Optional<User> findByUsername(String username);
}
