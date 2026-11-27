package com.library.repository;

import com.library.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String>, JpaSpecificationExecutor<User> {
    Optional<User> findByName(String name);
    Optional<User> findByNameAndPassword(String name, String password);
    boolean existsByName(String name);
    boolean existsByPhone(String phone);
}
