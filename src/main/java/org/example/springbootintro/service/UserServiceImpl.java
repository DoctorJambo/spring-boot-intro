package org.example.springbootintro.service;

import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.example.springbootintro.dto.user.registration.UserRegistrationRequestDto;
import org.example.springbootintro.dto.user.registration.UserResponseDto;
import org.example.springbootintro.exception.EntityNotFoundException;
import org.example.springbootintro.exception.RegistrationException;
import org.example.springbootintro.mapper.UserMapper;
import org.example.springbootintro.model.Role;
import org.example.springbootintro.model.ShoppingCart;
import org.example.springbootintro.model.User;
import org.example.springbootintro.repository.RoleRepository;
import org.example.springbootintro.repository.ShoppingCartRepository;
import org.example.springbootintro.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ShoppingCartRepository shoppingCartRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponseDto register(UserRegistrationRequestDto userRequestDto)
            throws RegistrationException {
        if (userRepository.existsByEmail(userRequestDto.getEmail())) {
            throw new RegistrationException(
                    "email: " + userRequestDto.getEmail() + " already exist");
        }

        User user = userMapper.toUser(userRequestDto);
        user.setPassword(passwordEncoder.encode(userRequestDto.getPassword()));

        Role userRole = roleRepository.findByName(Role.RoleName.USER)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Role " + Role.RoleName.USER + " not found"));
        user.setRoles(new HashSet<>(Set.of(userRole)));

        User savedUser = userRepository.save(user);

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUser(savedUser);

        shoppingCartRepository.save(shoppingCart);

        return userMapper.toUserDto(savedUser);
    }
}
