package com.learning.springboot.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.learning.springboot.entity.User;

@Repository
public class InMemoryUserRepository implements UserRepository {

    private final ConcurrentMap<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public List<User> findAll() {
        return users.values().stream()
                .map(this::copyOf)
                .sorted(Comparator.comparing(User::getId))
                .toList();
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(users.get(id))
                .map(this::copyOf);
    }

    @Override
    public Optional<User> findByEmailIgnoreCase(String email) {
        return users.values().stream()
                .filter(user -> user.getEmail().equalsIgnoreCase(email))
                .map(this::copyOf)
                .findFirst();
    }

    @Override
    public User save(User user) {
        User userToStore = copyOf(user);
        if (userToStore.getId() == null) {
            userToStore.setId(nextId.getAndIncrement());
        }
        users.put(userToStore.getId(), userToStore);
        return copyOf(userToStore);
    }

    @Override
    public void deleteById(Long id) {
        users.remove(id);
    }

    private User copyOf(User user) {
        return new User(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.isActive());
    }
}
