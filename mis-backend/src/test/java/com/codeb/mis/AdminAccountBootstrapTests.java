package com.codeb.mis;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.codeb.mis.config.AdminAccountBootstrap;
import com.codeb.mis.user.Role;
import com.codeb.mis.user.User;
import com.codeb.mis.user.UserRepository;
import com.codeb.mis.user.UserStatus;

@ExtendWith(MockitoExtension.class)
class AdminAccountBootstrapTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void createsAdminWithNormalizedEmailAndEncodedPassword() throws Exception {
        when(userRepository.existsByEmailIgnoreCase("admin@example.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongAdmin1!")).thenReturn("bcrypt-hash");

        AdminAccountBootstrap bootstrap = new AdminAccountBootstrap(
                userRepository,
                passwordEncoder,
                "Initial Admin",
                "ADMIN@example.com",
                "StrongAdmin1!");
        bootstrap.run(null);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(userCaptor.capture());
        User createdUser = userCaptor.getValue();
        org.junit.jupiter.api.Assertions.assertEquals("admin@example.com", createdUser.getEmail());
        org.junit.jupiter.api.Assertions.assertEquals(Role.ADMIN, createdUser.getRole());
        org.junit.jupiter.api.Assertions.assertEquals(UserStatus.ACTIVE, createdUser.getStatus());
        org.junit.jupiter.api.Assertions.assertEquals("bcrypt-hash", createdUser.getPasswordHash());
    }

    @Test
    void rejectsMissingBootstrapCredentialsWithoutWritingToRepository() {
        AdminAccountBootstrap bootstrap = new AdminAccountBootstrap(
                userRepository,
                passwordEncoder,
                "Initial Admin",
                "admin@example.com",
                "");

        assertThrows(IllegalStateException.class, () -> bootstrap.run(null));
        verify(userRepository, never()).saveAndFlush(any(User.class));
    }
}
