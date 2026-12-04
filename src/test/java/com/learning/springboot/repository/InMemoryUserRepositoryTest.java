package com.learning.springboot.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.learning.springboot.entity.User;

class InMemoryUserRepositoryTest {

    @Test
    void savesAndFindsUserUsingIndependentCopies() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        User source = user(null, "Ana", "ana@example.com");

        User saved = repository.save(source);
        User found = repository.findById(saved.getId()).orElseThrow();

        assertEquals(1L, saved.getId());
        assertNull(source.getId());
        assertNotSame(source, saved);
        assertNotSame(saved, found);
        assertEquals("Ana", found.getFirstName());

        source.setFirstName("Cambio externo");
        assertEquals("Ana", repository.findById(saved.getId()).orElseThrow().getFirstName());
    }

    @Test
    void findsAllUsersAsIndependentCopies() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        repository.save(user(null, "Bruno", "bruno@example.com"));
        repository.save(user(null, "Ana", "ana@example.com"));

        List<User> users = repository.findAll();

        assertEquals(2, users.size());
        assertEquals("Bruno", users.get(0).getFirstName());
        assertEquals("Ana", users.get(1).getFirstName());
        assertNotSame(repository.findById(1L).orElseThrow(), users.get(0));
    }

    @Test
    void changingUserFoundByIdDoesNotChangeStoredUser() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        User saved = repository.save(user(null, "Ana", "ana@example.com"));

        User found = repository.findById(saved.getId()).orElseThrow();
        found.setFirstName("Cambio sin guardar");

        assertEquals("Ana", repository.findById(saved.getId()).orElseThrow().getFirstName());
    }

    @Test
    void changingUserFromFindAllDoesNotChangeStoredUser() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        User saved = repository.save(user(null, "Ana", "ana@example.com"));

        repository.findAll().get(0).setFirstName("Cambio sin guardar");

        assertEquals("Ana", repository.findById(saved.getId()).orElseThrow().getFirstName());
    }

    @Test
    void saveReplacesStoredUserWhenUpdating() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        User saved = repository.save(user(null, "Ana", "ana@example.com"));
        User update = repository.findById(saved.getId()).orElseThrow();
        update.setFirstName("Ana María");
        update.setEmail("ana.maria@example.com");

        User updated = repository.save(update);
        User found = repository.findById(saved.getId()).orElseThrow();

        assertEquals(saved.getId(), updated.getId());
        assertEquals("Ana María", found.getFirstName());
        assertEquals("ana.maria@example.com", found.getEmail());
    }

    private User user(Long id, String firstName, String email) {
        return new User(id, firstName, "Apellido", email, true);
    }
}
