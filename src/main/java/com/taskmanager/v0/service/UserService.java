package com.taskmanager.v0.service;

import com.taskmanager.v0.model.User;
import com.taskmanager.v0.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {

        return userRepository.saveUser(user);
    }

    public User getUserById(Long id) {

        return userRepository.findUserById(id);
    }

    public User getUserByUsername(String username) {

        return userRepository.findUserbyUsername(username);
    }

    public User getUserByEmail(String email) {

        return userRepository.findUserbyEmail(email);
    }

    public List<User> getAllUsers() {

        return userRepository.findAllUsers();
    }

    public User updateUser(Long id, User updatedBody) {
        User user = userRepository.findUserById(id);

        if (user == null) return null;

        user.setUsername(updatedBody.getUsername());
        user.setEmail(updatedBody.getEmail());
        user.setPasswordHash(updatedBody.getPasswordHash());


        return userRepository.saveUser(user);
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
