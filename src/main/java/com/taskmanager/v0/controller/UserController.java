package com.taskmanager.v0.controller;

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
    public User createUser(@Valid @RequestBody User user) {

        return userService.createUser(user);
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
    public User getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User with id " + id + " not found"
            );
        }

        return user;
    }

    @GetMapping("/username/{username}")
    public User getUserByUsername(@PathVariable String username) {
        User user = userService.getUserByUsername(username);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User with username " + username + " not found");
        }

        return user;
    }

    @GetMapping("/email/{email}")
    public User getUserByEmail(@PathVariable String email) {
        User user = userService.getUserByEmail(email);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User with email " + email + " not found");
        }

        return user;
    }

    @GetMapping
    public List<User> getAllUsers() {

        return userService.getAllUsers();
    }

    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id, @Valid @RequestBody User updatedBody) {
        User user = userService.updateUser(id, updatedBody);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot update. User with id " + id + " not found");
        }

        return user;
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
