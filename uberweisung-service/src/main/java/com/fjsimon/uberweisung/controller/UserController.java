package com.fjsimon.uberweisung.controller;

import com.fjsimon.uberweisung.domain.mappers.UberweisungMapper;
import com.fjsimon.uberweisung.domain.repository.User;
import com.fjsimon.uberweisung.domain.service.request.LoginRequest;
import com.fjsimon.uberweisung.domain.service.response.UserResponse;
import com.fjsimon.uberweisung.service.impl.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpServerErrorException;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserServiceImpl userService;

    private final UberweisungMapper mapper;

    @PostMapping("/signin")
    public String login(@RequestBody @Valid LoginRequest loginRequest) {

        log.info("POST login");

        return userService.signin(loginRequest.getUsername(), loginRequest.getPassword())
                .orElseThrow(()-> new HttpServerErrorException(HttpStatus.FORBIDDEN, "Login Failed"));
    }

    @PostMapping("/signup")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse signup(@RequestBody @Valid LoginRequest loginRequest) {

        log.info("POST signup");

        return mapper.map(userService.signup(loginRequest.getUsername(), loginRequest.getPassword(),
                loginRequest.getFirstName(), loginRequest.getLastName())
                .orElseThrow(() -> new HttpServerErrorException(HttpStatus.BAD_REQUEST, "User already exists")));
    }

    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<User> getAllUsers() {

        log.info("GET getAllUsers");

        return userService.getAll();
    }

}