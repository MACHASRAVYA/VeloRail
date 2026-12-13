
package com.velorail.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.velorail.model.User;
import com.velorail.enums.UserRole;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(UserRole role);
}
