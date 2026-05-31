package com.corpcards.modules.identity.service;

import com.corpcards.common.exception.BusinessException;
import com.corpcards.common.exception.DuplicateResourceException;
import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.identity.dto.AuthDtos;
import com.corpcards.modules.identity.entity.User;
import com.corpcards.modules.identity.repository.UserRepository;
import com.corpcards.security.CustomUserDetails;
import com.corpcards.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditService auditService;

    @Transactional
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        Authentication auth = authenticationManager.authenticate (new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        String accessToken = jwtTokenProvider.generateToken(userDetails);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
        auditService.log(userDetails.getUserId(), "LOGIN", "User", null);
        log.info("User logged in: {}", request.getEmail());
        return new AuthDtos.AuthResponse(accessToken, refreshToken,
                userDetails.getUserId(), extractName(userDetails), request.getEmail(), userDetails.getRole());
    }

    private String extractName(CustomUserDetails ud) {
        return userRepository.findById(ud.getUserId()).map(User::getName).orElse("");
    }

    @Transactional
    public AuthDtos.UserResponse register(AuthDtos.RegisterRequest request) {
        if (userRepository.existsByEmailAndDeletedFalse(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(request.getRole() != null ? request.getRole() : User.UserRole.EMPLOYEE)
                .status(User.UserStatus.ACTIVE)
                .build();
        user = userRepository.save(user);
        auditService.log(user.getUserId(), "REGISTER", "User", null);
        log.info("User registered: {}", user.getEmail());
        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public Page<AuthDtos.UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toUserResponse);
    }

    @Transactional(readOnly = true)
    public AuthDtos.UserResponse getUserById(Long userId) {
        User user = userRepository.findByUserIdAndDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return toUserResponse(user);
    }

    @Transactional
    public AuthDtos.UserResponse updateUser(Long userId, AuthDtos.UpdateUserRequest request, Long currentUserId) {
        User user = userRepository.findByUserIdAndDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        if (request.getName() != null) user.setName(request.getName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getStatus() != null) user.setStatus(request.getStatus());
        user = userRepository.save(user);
        auditService.log(currentUserId, "UPDATE_USER", "User:" + userId, null);
        return toUserResponse(user);
    }

    @Transactional
    public void changePassword(Long userId, AuthDtos.ChangePasswordRequest request) {
        User user = userRepository.findByUserIdAndDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BusinessException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        auditService.log(userId, "CHANGE_PASSWORD", "User:" + userId, null);
    }

    @Transactional
    public void deleteUser(Long userId, Long currentUserId) {
        User user = userRepository.findByUserIdAndDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        user.softDelete(String.valueOf(currentUserId));
        userRepository.save(user);
        auditService.log(currentUserId, "DELETE_USER", "User:" + userId, null);
    }

    private AuthDtos.UserResponse toUserResponse(User user) {
        AuthDtos.UserResponse r = new AuthDtos.UserResponse();
        r.setUserId(user.getUserId());
        r.setName(user.getName());
        r.setEmail(user.getEmail());
        r.setPhone(user.getPhone());
        r.setRole(user.getRole().name());
        r.setStatus(user.getStatus().name());
        r.setCreatedAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : null);
        r.setUpdatedAt(user.getUpdatedAt() != null ? user.getUpdatedAt().toString() : null);
        return r;
    }
}
