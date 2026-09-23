package com.taskmanager.v0.controller;

import com.taskmanager.v0.dto.UserRegistrationRequest;
import com.taskmanager.v0.dto.UserResponse;
import com.taskmanager.v0.dto.UserUpdateRequest;
import com.taskmanager.v0.model.User;
import com.taskmanager.v0.service.TaskService;
import com.taskmanager.v0.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public UserResponse createUser(@Valid @RequestBody UserRegistrationRequest userRegistrationRequest) {

        return userService.createUser(userRegistrationRequest);
    }

//    @PostMapping
//    public Object createUser(@Valid @RequestBody User user) {
//        try {
//            return userService.createUser(user);
//        } catch (Exception e) {
//            // This bypasses Spring's security guards and prints the exact database crash reason to your screen
//            java.util.Map<String, String> errorDetail = new java.util.HashMap<>();
//            errorDetail.put("status", "500");
//            errorDetail.put("javaException", e.getClass().getName());
//            errorDetail.put("realDatabaseError", e.getMessage());
//            return errorDetail;
//        }
//    }


    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id) {
        UserResponse userResponse = userService.getUserById(id);

        if (userResponse == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User with id " + id + " not found"
            );
        }

        return userResponse;
    }

    @GetMapping("/username/{username}")
    public UserResponse getUserByUsername(@PathVariable String username) {
        UserResponse userResponse = userService.getUserByUsername(username);

        if (userResponse == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User with username " + username + " not found");
        }

        return userResponse;
    }

    @GetMapping("/email/{email}")
    public UserResponse getUserByEmail(@PathVariable String email) {
        UserResponse userResponse = userService.getUserByEmail(email);

        if (userResponse == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User with email " + email + " not found");
        }

        return userResponse;
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {

        return userService.getAllUsers();
    }

    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest userUpdateRequest) {
        UserResponse userResponse = userService.updateUser(id, userUpdateRequest);

        if (userResponse == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot update. User with id " + id + " not found");
        }

        return userResponse;
    }

    @DeleteMapping("/{id}")
    public void deleteUserById(@PathVariable Long id) {
        boolean deleted = userService.deleteUserById(id);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot delete. User with id " + id + " not found");
        }
    }

    @DeleteMapping("/username/{username}")
    public void deleteUserByUsername(@PathVariable String username) {
        boolean deleted = userService.deleteUserByUsername(username);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot delete. User with username " + username + " not found");
        }
    }

    @DeleteMapping("/email/{email}")
    public void deleteUserByEmail(@PathVariable String email) {
        boolean deleted = userService.deleteUserByEmail(email);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot delete. User with email " + email + " not found");
        }
    }
}
