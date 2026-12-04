package com.learning.springboot.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.learning.springboot.dto.request.UserRequest;
import com.learning.springboot.dto.response.UserResponse;
import com.learning.springboot.entity.User;
import com.learning.springboot.exception.DuplicateEmailException;
import com.learning.springboot.exception.UserNotFoundException;
import com.learning.springboot.mapper.UserMapper;
import com.learning.springboot.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class DefaultUserServiceTest {

    @Mock
    private UserRepository userRepository;

    private DefaultUserService userService;

    @BeforeEach
    void setUp() {
        userService = new DefaultUserService(userRepository, new UserMapper());
    }

    @Test
    void createsUser() {
        UserRequest request = request("ana@example.com");
        when(userRepository.findByEmailIgnoreCase("ana@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserResponse response = userService.create(request);

        assertEquals(1L, response.getId());
        assertEquals("Ana", response.getFirstName());
        assertEquals("ana@example.com", response.getEmail());
        assertTrue(response.isActive());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void findsAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(
                new User(1L, "Ana", "Pérez", "ana@example.com", true)));

        List<UserResponse> response = userService.findAll();

        assertEquals(1, response.size());
        assertEquals(1L, response.get(0).getId());
    }

    @Test
    void findsUserById() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(new User(1L, "Ana", "Pérez", "ana@example.com", true)));

        UserResponse response = userService.findById(1L);

        assertEquals("ana@example.com", response.getEmail());
    }

    @Test
    void updatesUser() {
        User existingUser = new User(1L, "Ana", "Pérez", "ana@example.com", false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.findByEmailIgnoreCase("ana.nueva@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        UserResponse response = userService.update(1L, request("ana.nueva@example.com"));

        assertEquals("ana.nueva@example.com", response.getEmail());
        assertTrue(response.isActive());
        verify(userRepository).save(existingUser);
    }

    @Test
    void deletesUser() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(new User(1L, "Ana", "Pérez", "ana@example.com", true)));

        userService.delete(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    void rejectsDuplicateEmail() {
        when(userRepository.findByEmailIgnoreCase("ana@example.com"))
                .thenReturn(Optional.of(new User(2L, "Ana", "Pérez", "ana@example.com", true)));

        assertThrows(DuplicateEmailException.class, () -> userService.create(request("ana@example.com")));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void rejectsDuplicateEmailIgnoringCase() {
        when(userRepository.findByEmailIgnoreCase("ANA@EXAMPLE.COM"))
                .thenReturn(Optional.of(new User(2L, "Ana", "Pérez", "ana@example.com", true)));

        assertThrows(DuplicateEmailException.class, () -> userService.create(request("ANA@EXAMPLE.COM")));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void trimsWhitespaceAroundEmail() {
        when(userRepository.findByEmailIgnoreCase("ana@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserResponse response = userService.create(request("  ana@example.com  "));

        assertEquals("ana@example.com", response.getEmail());
        verify(userRepository).findByEmailIgnoreCase("ana@example.com");
    }

    @Test
    void allowsUpdatingUserWithoutChangingItsOwnEmail() {
        User existingUser = new User(1L, "Ana", "Pérez", "ana@example.com", true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.findByEmailIgnoreCase("ana@example.com")).thenReturn(Optional.of(existingUser));
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        UserResponse response = userService.update(1L, request("ana@example.com"));

        assertEquals("ana@example.com", response.getEmail());
        verify(userRepository).save(existingUser);
    }

    @Test
    void rejectsUpdateForMissingUser() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.update(99L, request("ana@example.com")));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void rejectsDeletingMissingUser() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.delete(99L));
        verify(userRepository, never()).deleteById(99L);
    }

    private UserRequest request(String email) {
        return new UserRequest("Ana", "Pérez", email, true);
    }
}
