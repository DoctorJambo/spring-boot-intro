package org.example.springbootintro.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.springbootintro.dto.user.login.UserLoginRequestDto;
import org.example.springbootintro.dto.user.login.UserLoginResponseDto;
import org.example.springbootintro.dto.user.registration.UserRegistrationRequestDto;
import org.example.springbootintro.dto.user.registration.UserResponseDto;
import org.example.springbootintro.exception.RegistrationException;
import org.example.springbootintro.security.AuthenticationService;
import org.example.springbootintro.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "user management", description = "Endpoint for user's authentication")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    private final UserService userService;
    private final AuthenticationService authenticationService;

    @Operation(summary = "registration", description = "able to register on the website")
    @ApiResponse(responseCode = "201", description = "successful registration")
    @ApiResponse(responseCode = "400", description = "can not registered")
    @PostMapping("/registration")
    public UserResponseDto register(@RequestBody @Valid UserRegistrationRequestDto requestDto)
            throws RegistrationException {
        return userService.register(requestDto);
    }

    @Operation(summary = "login", description = "able to login on the website")
    @ApiResponse(responseCode = "201", description = "successful authentification")
    @ApiResponse(responseCode = "400", description = "authentication rejected")
    @PostMapping("/login")
    public UserLoginResponseDto login(@RequestBody @Valid UserLoginRequestDto request) {
        return authenticationService.authenticate(request);
    }
}
