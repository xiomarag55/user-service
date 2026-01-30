package org.userService.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.userService.dto.LoginRequest;
import org.userService.dto.LoginResponse;
import org.userService.dto.UserRegisterRequest;
import org.userService.dto.UserRegisterResponse;
import org.userService.exception.InvalidCredentialException;
import org.userService.exception.UserExistsException;
import org.userService.model.Role;
import org.userService.model.User;
import org.userService.repository.UserRepository;
import org.userService.security.JwtProvider;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public UserService(UserRepository repository,
                       PasswordEncoder passwordEncoder,
                       JwtProvider jwtProvider) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
    }

    public LoginResponse login(LoginRequest request) {

        User user = repository.findByEmail(request.email())
                .orElseThrow(() -> new UserExistsException("The user not exist"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialException("Invalid credentials");
        }

        String token = jwtProvider.generateToken(user);
        return new LoginResponse(token);
    }

    public UserRegisterResponse register(UserRegisterRequest request) {

        if (repository.findByEmail(request.email()).isPresent()) {
            throw new UserExistsException("The user exist");
        }

        User user = new User();
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);

        repository.save(user);


        return new UserRegisterResponse(user.getEmail(), "CREATED");
    }
}
