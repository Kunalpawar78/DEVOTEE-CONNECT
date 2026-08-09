package com.mahakal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mahakal.custom_exceptions.ResourceNotFoundException;
import com.mahakal.dao.UserDao;
import com.mahakal.dtos.UserIdResponse;
import com.mahakal.entities.UserEntity;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
public class InternalUserController {

    private final UserDao userDao;

    @GetMapping("/by-email/{email}")
    public ResponseEntity<UserIdResponse> getUserIdByEmail(@PathVariable String email) {
        UserEntity user = userDao.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return ResponseEntity.ok(new UserIdResponse(user.getId()));
    }
}