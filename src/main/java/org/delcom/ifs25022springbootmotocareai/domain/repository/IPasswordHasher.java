package org.delcom.ifs25022springbootmotocareai.domain.repository;

public interface IPasswordHasher {
    String hash(String raw);

    boolean matches(String raw, String hash);
}
