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

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    private void verifyOwnershipOrAdmin(UserResponse userResponse, Principal principal) {
        if (("admin".equals(principal.getName())) || (userResponse.getUsername().equals(principal.getName()))) return;

        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: you can only modify or delete your own account");
    }

    @PostMapping
    public UserResponse createUser(@Valid @RequestBody UserRegistrationRequest userRegistrationRequest) {

        return userService.createUser(userRegistrationRequest);
    }

    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id, Principal principal) {
        UserResponse userResponse = userService.getUserById(id);

        if (userResponse == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User with id " + id + " not found"
            );
        }

        verifyOwnershipOrAdmin(userResponse, principal);

        return userResponse;
    }

    @GetMapping("/username/{username}")
    public UserResponse getUserByUsername(@PathVariable String username, Principal principal) {
        UserResponse userResponse = userService.getUserByUsername(username);

        if (userResponse == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User with username " + username + " not found");
        }

        verifyOwnershipOrAdmin(userResponse, principal);

        return userResponse;
    }

    @GetMapping("/email/{email}")
    public UserResponse getUserByEmail(@PathVariable String email, Principal principal) {
        UserResponse userResponse = userService.getUserByEmail(email);

        if (userResponse == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User with email " + email + " not found");
        }

        verifyOwnershipOrAdmin(userResponse, principal);

        return userResponse;
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {

        return userService.getAllUsers();
    }

    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest userUpdateRequest, Principal principal) {
        UserResponse userResponse = userService.getUserById(id);

        if (userResponse == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot update. User with id " + id + " not found");
        }

        verifyOwnershipOrAdmin(userResponse, principal);

        return userService.updateUser(id, userUpdateRequest);
    }

    @DeleteMapping("/{id}")
    public void deleteUserById(@PathVariable Long id, Principal principal) {
        UserResponse userResponse = userService.getUserById(id);

        if (userResponse == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot delete: User with id " + id + "  not found");
        }

        verifyOwnershipOrAdmin(userResponse, principal);


        boolean deleted = userService.deleteUserById(id);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot delete. User with id " + id + " not found");
        }
    }

    @DeleteMapping("/username/{username}")
    public void deleteUserByUsername(@PathVariable String username, Principal principal) {
        UserResponse userResponse = userService.getUserByUsername(username);

        if (userResponse == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot delete: User with username " + username + "  not found");
        }

        verifyOwnershipOrAdmin(userResponse, principal);

        boolean deleted = userService.deleteUserByUsername(username);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot delete. User with username " + username + " not found");
        }
    }

    @DeleteMapping("/email/{email}")
    public void deleteUserByEmail(@PathVariable String email, Principal principal) {
        UserResponse userResponse = userService.getUserByEmail(email);

        if (userResponse == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot delete: User with email " + email + "  not found");
        }

        verifyOwnershipOrAdmin(userResponse, principal);

        boolean deleted = userService.deleteUserByEmail(email);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot delete. User with email " + email + " not found");
        }
    }
}
