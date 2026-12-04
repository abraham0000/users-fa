package com.learning.springboot.repository;

import java.util.List;
import java.util.Optional;

import com.learning.springboot.entity.User;

public interface UserRepository {

    List<User> findAll();

    Optional<User> findById(Long id);

    Optional<User> findByEmailIgnoreCase(String email);

    User save(User user);

    void deleteById(Long id);
}
