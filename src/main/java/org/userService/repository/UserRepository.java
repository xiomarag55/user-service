package org.userService.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.userService.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);
}
