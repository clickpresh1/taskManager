package com.taskmanager.v0.service;

import com.taskmanager.v0.dto.UserRegistrationRequest;
import com.taskmanager.v0.dto.UserResponse;
import com.taskmanager.v0.dto.UserUpdateRequest;
import com.taskmanager.v0.model.User;
import com.taskmanager.v0.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private UserResponse convertToResponse(User user) {
        if (user == null) return null;

        return new UserResponse(user.getId(), user.getUsername(), user.getEmail());
    }

    public UserResponse createUser(UserRegistrationRequest userRegistrationRequest) {
        String hash = passwordEncoder.encode(userRegistrationRequest.getPassword());

        User user = new User(null, userRegistrationRequest.getUsername(), userRegistrationRequest.getEmail(), hash, "USER");

        return convertToResponse(userRepository.saveUser(user));
    }

    public UserResponse getUserById(Long id) {

        return convertToResponse(userRepository.findUserById(id));
    }

    public  UserResponse getUserByUsername(String username) {

        return convertToResponse(userRepository.findUserbyUsername(username));
    }

    public UserResponse getUserByEmail(String email) {

        return convertToResponse(userRepository.findUserbyEmail(email));
    }

    public List<UserResponse> getAllUsers() {

        return userRepository.findAllUsers().stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    public UserResponse updateUser(Long id, UserUpdateRequest userUpdateRequest) {
        User user = userRepository.findUserById(id);

        if (user == null) return null;

        user.setUsername(userUpdateRequest.getUsername());
        user.setEmail(userUpdateRequest.getEmail());

        String pass = userUpdateRequest.getPassword();

        if ((pass != null) && (!pass.trim().isEmpty())) {
            String hash = passwordEncoder.encode(pass);
            user.setPasswordHash(hash);
        }

        return convertToResponse(userRepository.saveUser(user));
    }

    public boolean deleteUserById(Long id) {

        return userRepository.deleteUserById(id) == 1;
    }

    public boolean deleteUserByUsername(String username) {

        return userRepository.deleteUserByUsername(username) == 1;
    }

    public boolean deleteUserByEmail(String email) {

        return userRepository.deleteUserByEmail(email) == 1;
    }
}
