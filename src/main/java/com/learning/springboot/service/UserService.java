package com.learning.springboot.service;

import java.util.List;

import com.learning.springboot.dto.request.UserRequest;
import com.learning.springboot.dto.response.UserResponse;

public interface UserService {

    List<UserResponse> findAll();

    UserResponse findById(Long id);

    UserResponse create(UserRequest request);

    UserResponse update(Long id, UserRequest request);

    void delete(Long id);
}
