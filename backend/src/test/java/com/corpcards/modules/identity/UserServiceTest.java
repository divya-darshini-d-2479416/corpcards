package com.corpcards.modules.identity;

import com.corpcards.common.exception.BusinessException;
import com.corpcards.common.exception.DuplicateResourceException;
import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.identity.dto.AuthDtos;
import com.corpcards.modules.identity.entity.User;
import com.corpcards.modules.identity.repository.UserRepository;
import com.corpcards.modules.identity.service.AuditService;
import com.corpcards.modules.identity.service.UserService;
import com.corpcards.security.CustomUserDetails;
import com.corpcards.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private AuditService auditService;

    @InjectMocks private UserService userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .userId(1L)
                .name("Alice Cardholder")
                .email("alice@corp.com")
                .passwordHash("$2a$12$hashedPassword")
                .role(User.UserRole.EMPLOYEE)
                .status(User.UserStatus.ACTIVE)
                .build();
    }

    // ── Registration ────────────────────────────────────────────────────────
    @Nested
    @DisplayName("register()")
    class Register {

        @Test
        @DisplayName("should register new user successfully")
        void register_success() {
            AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest();
            req.setName("Alice Cardholder");
            req.setEmail("alice@corp.com");
            req.setPassword("Secret123");
            req.setPhone("555-0101");

            when(userRepository.existsByEmailAndDeletedFalse("alice@corp.com")).thenReturn(false);
            when(passwordEncoder.encode("Secret123")).thenReturn("$2a$12$hashedPassword");
            when(userRepository.save(any(User.class))).thenReturn(sampleUser);

            AuthDtos.UserResponse result = userService.register(req);

            assertThat(result).isNotNull();
            assertThat(result.getEmail()).isEqualTo("alice@corp.com");
            assertThat(result.getName()).isEqualTo("Alice Cardholder");
            verify(userRepository).save(any(User.class));
            verify(auditService).log(anyLong(), eq("REGISTER"), eq("User"), isNull());
        }

        @Test
        @DisplayName("should throw DuplicateResourceException when email already exists")
        void register_duplicateEmail_throws() {
            AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest();
            req.setEmail("alice@corp.com");
            req.setPassword("Secret123");
            req.setName("Alice");

            when(userRepository.existsByEmailAndDeletedFalse("alice@corp.com")).thenReturn(true);

            assertThatThrownBy(() -> userService.register(req))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("alice@corp.com");
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("should default role to EMPLOYEE when not specified")
        void register_defaultRole() {
            AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest();
            req.setName("Bob"); req.setEmail("bob@corp.com"); req.setPassword("pass1234");

            when(userRepository.existsByEmailAndDeletedFalse(any())).thenReturn(false);
            when(passwordEncoder.encode(any())).thenReturn("hashed");
            when(userRepository.save(any())).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u = User.builder().userId(2L).name(u.getName()).email(u.getEmail())
                        .role(u.getRole()).status(User.UserStatus.ACTIVE).passwordHash("hashed").build();
                return u;
            });

            AuthDtos.UserResponse result = userService.register(req);
            assertThat(result.getRole()).isEqualTo("EMPLOYEE");
        }
    }

    // ── Get User ─────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("getUserById()")
    class GetUser {

        @Test
        @DisplayName("should return user when found")
        void getUser_found() {
            when(userRepository.findByUserIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleUser));
            AuthDtos.UserResponse result = userService.getUserById(1L);
            assertThat(result.getUserId()).isEqualTo(1L);
            assertThat(result.getEmail()).isEqualTo("alice@corp.com");
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when user not found")
        void getUser_notFound_throws() {
            when(userRepository.findByUserIdAndDeletedFalse(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> userService.getUserById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    // ── Update User ───────────────────────────────────────────────────────────
    @Nested
    @DisplayName("updateUser()")
    class UpdateUser {

        @Test
        @DisplayName("should update name and phone")
        void update_success() {
            AuthDtos.UpdateUserRequest req = new AuthDtos.UpdateUserRequest();
            req.setName("Alice Updated"); req.setPhone("555-9999");

            when(userRepository.findByUserIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleUser));
            when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            AuthDtos.UserResponse result = userService.updateUser(1L, req, 1L);
            assertThat(result.getName()).isEqualTo("Alice Updated");
            assertThat(result.getPhone()).isEqualTo("555-9999");
        }
    }

    // ── Change Password ───────────────────────────────────────────────────────
    @Nested
    @DisplayName("changePassword()")
    class ChangePassword {

        @Test
        @DisplayName("should change password when current password matches")
        void changePassword_success() {
            AuthDtos.ChangePasswordRequest req = new AuthDtos.ChangePasswordRequest();
            req.setCurrentPassword("oldPass"); req.setNewPassword("newPass123");

            when(userRepository.findByUserIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleUser));
            when(passwordEncoder.matches("oldPass", sampleUser.getPasswordHash())).thenReturn(true);
            when(passwordEncoder.encode("newPass123")).thenReturn("$newHash");
            when(userRepository.save(any())).thenReturn(sampleUser);

            assertThatCode(() -> userService.changePassword(1L, req)).doesNotThrowAnyException();
            verify(userRepository).save(argThat(u -> u.getPasswordHash().equals("$newHash")));
        }

        @Test
        @DisplayName("should throw BusinessException when current password is wrong")
        void changePassword_wrongCurrent_throws() {
            AuthDtos.ChangePasswordRequest req = new AuthDtos.ChangePasswordRequest();
            req.setCurrentPassword("wrongPass"); req.setNewPassword("newPass");

            when(userRepository.findByUserIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleUser));
            when(passwordEncoder.matches("wrongPass", sampleUser.getPasswordHash())).thenReturn(false);

            assertThatThrownBy(() -> userService.changePassword(1L, req))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Current password is incorrect");
        }
    }

    // ── Delete User ───────────────────────────────────────────────────────────
    @Nested
    @DisplayName("deleteUser()")
    class DeleteUser {

        @Test
        @DisplayName("should soft-delete user")
        void delete_success() {
            when(userRepository.findByUserIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleUser));
            when(userRepository.save(any())).thenReturn(sampleUser);

            assertThatCode(() -> userService.deleteUser(1L, 99L)).doesNotThrowAnyException();
            assertThat(sampleUser.isDeleted()).isTrue();
            verify(auditService).log(eq(99L), eq("DELETE_USER"), contains("1"), isNull());
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when user not found")
        void delete_notFound_throws() {
            when(userRepository.findByUserIdAndDeletedFalse(999L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> userService.deleteUser(999L, 1L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
