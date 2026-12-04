package com.learning.springboot.mapper;

import org.springframework.stereotype.Component;

import com.learning.springboot.dto.request.UserRequest;
import com.learning.springboot.dto.response.UserResponse;
import com.learning.springboot.entity.User;

@Component
public class UserMapper {

    public User toEntity(UserRequest request) {
        return new User(
                null,
                request.getFirstName().trim(),
                request.getLastName().trim(),
                request.getEmail().trim(),
                request.isActive());
    }

    public void updateEntity(User user, UserRequest request) {
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(request.getEmail().trim());
        user.setActive(request.isActive());
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.isActive());
    }
}
