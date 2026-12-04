package com.fruitvendor.repository;

import com.fruitvendor.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Spring Data JPA writes the SQL for us from the method name
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
