package com.crferp.backendapi.service;

import com.crferp.backendapi.model.User;
import com.crferp.backendapi.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.crferp.backendapi.model.LoginResponse;
import com.crferp.backendapi.model.User;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    public LoginResponse login(String username, String password) {
        Optional<User> opt = userRepository.findByUsername(username);
        if (opt.isEmpty()) {
            return new LoginResponse(false, "User not found", null, null);
        }

        User user = opt.get();

        // TODO: later use hashed passwords
        if (!user.getPassword().equals(password)) {
            return new LoginResponse(false, "Invalid password", null, null);
        }

        return new LoginResponse(true, "Login successful", user.getUsername(), user.getRole());
    }

}
