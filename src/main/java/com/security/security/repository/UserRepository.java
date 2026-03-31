package com.security.security.repository;

import com.security.security.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import javax.swing.text.html.Option;
import java.util.Optional;

@EnableJpaRepositories
public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByUsername(String username); // matches entity field

    Boolean existsByUsername(String username); // matches entity field
}
