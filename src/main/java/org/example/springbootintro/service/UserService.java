package org.example.springbootintro.service;

import org.example.springbootintro.dto.user.registration.UserRegistrationRequestDto;
import org.example.springbootintro.dto.user.registration.UserResponseDto;
import org.example.springbootintro.exception.RegistrationException;

public interface UserService {
    UserResponseDto register(UserRegistrationRequestDto requestDto) throws RegistrationException;
}
