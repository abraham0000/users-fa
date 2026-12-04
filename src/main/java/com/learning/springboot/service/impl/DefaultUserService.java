package com.learning.springboot.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learning.springboot.dto.request.UserRequest;
import com.learning.springboot.dto.response.UserResponse;
import com.learning.springboot.entity.User;
import com.learning.springboot.exception.DuplicateEmailException;
import com.learning.springboot.exception.UserNotFoundException;
import com.learning.springboot.mapper.UserMapper;
import com.learning.springboot.repository.UserRepository;
import com.learning.springboot.service.UserService;

@Service
public class DefaultUserService implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public DefaultUserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    public UserResponse findById(Long id) {
        return userMapper.toResponse(getUser(id));
    }

    @Override
    public synchronized UserResponse create(UserRequest request) {
        validateEmailIsAvailable(request.getEmail(), null);
        User user = userMapper.toEntity(request);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public synchronized UserResponse update(Long id, UserRequest request) {
        User user = getUser(id);
        validateEmailIsAvailable(request.getEmail(), id);
        userMapper.updateEntity(user, request);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public synchronized void delete(Long id) {
        getUser(id);
        userRepository.deleteById(id);
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    private void validateEmailIsAvailable(String email, Long currentUserId) {
        userRepository.findByEmailIgnoreCase(email.trim())
                .filter(existingUser -> !existingUser.getId().equals(currentUserId))
                .ifPresent(existingUser -> {
                    throw new DuplicateEmailException(email.trim());
                });
    }
}
