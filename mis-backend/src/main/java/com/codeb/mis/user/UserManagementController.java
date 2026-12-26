package com.codeb.mis.user;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api")
public class UserManagementController {

    private final UserRepository userRepository;

    public UserManagementController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/admin/dashboard")
    public AdminDashboardResponse adminDashboard() {
        List<User> users = userRepository.findAllByRole(Role.SALES_PERSON);
        List<UserSummaryResponse> recentUsers = users.stream()
                .sorted((left, right) -> right.getCreatedAt().compareTo(left.getCreatedAt()))
                .limit(5)
                .map(UserSummaryResponse::from)
                .toList();
        long active = users.stream().filter(user -> user.getStatus() == UserStatus.ACTIVE).count();
        long inactive = users.size() - active;
        return new AdminDashboardResponse(users.size(), active, inactive, recentUsers);
    }

    @GetMapping("/admin/users")
    public List<UserSummaryResponse> listUsers() {
        return userRepository.findAllByRole(Role.SALES_PERSON).stream()
                .sorted((left, right) -> right.getCreatedAt().compareTo(left.getCreatedAt()))
                .map(UserSummaryResponse::from)
                .toList();
    }

    @PatchMapping("/admin/users/{userId}/status")
    public UserSummaryResponse updateStatus(
            @PathVariable Integer userId,
            @Valid @RequestBody UpdateUserStatusRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User was not found."));
        if (user.getRole() == Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Administrator accounts cannot be managed from User Management.");
        }
        if (currentUser != null
                && user.getEmail().equalsIgnoreCase(currentUser.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "An account cannot deactivate itself.");
        }
        user.updateStatus(request.status());
        return UserSummaryResponse.from(userRepository.saveAndFlush(user));
    }

    @GetMapping("/sales/profile")
    public ResponseEntity<UserSummaryResponse> salesProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmailIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User was not found."));
        return ResponseEntity.ok(UserSummaryResponse.from(user));
    }
}
