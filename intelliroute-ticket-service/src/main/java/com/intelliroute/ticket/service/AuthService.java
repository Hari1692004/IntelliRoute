package com.intelliroute.ticket.service;

import com.intelliroute.common.dto.JwtAuthenticationResponse;
import com.intelliroute.common.dto.LoginRequest;
import com.intelliroute.common.dto.UserRequestDto;
import com.intelliroute.common.dto.UserResponseDto;
import com.intelliroute.common.exception.BadRequestException;
import com.intelliroute.common.model.Role;
import com.intelliroute.common.model.User;
import com.intelliroute.common.model.enums.UserStatus;
import com.intelliroute.ticket.repository.RoleRepository;
import com.intelliroute.ticket.repository.UserRepository;
import com.intelliroute.ticket.security.JwtTokenProvider;
import com.intelliroute.ticket.security.UserPrincipal;
import com.intelliroute.ticket.security.TokenRefreshService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_TIME_DURATION = 24 * 60 * 60 * 1000; // 24 hours in milliseconds

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final UserService userService;
    private final TokenRefreshService tokenRefreshService;

    @Transactional
    public JwtAuthenticationResponse authenticateUser(LoginRequest loginRequest) {
        String usernameOrEmail = loginRequest.getUsernameOrEmail();
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        // Check if account is locked
        if (user.isAccountLocked()) {
            if (isLockTimeExpired(user)) {
                unlockUser(user);
            } else {
                throw new LockedException("Account is locked. Please try again later or contact support.");
            }
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            usernameOrEmail,
                            loginRequest.getPassword()
                    )
            );

            // Reset failed attempts on successful login
            resetFailedAttempts(user);

            SecurityContextHolder.getContext().setAuthentication(authentication);

            String accessToken = tokenProvider.generateAccessToken(authentication);
            String refreshToken = tokenRefreshService.createRefreshToken(user.getId()).getToken();

            // Update last login time
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);

            return JwtAuthenticationResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .user(userService.convertToDto(user))
                    .build();

        } catch (BadCredentialsException e) {
            handleFailedLogin(user);
            throw new BadRequestException("Invalid username/email or password");
        }
    }

    private void handleFailedLogin(User user) {
        int failedAttempts = user.getFailedAttempts() + 1;
        user.setFailedAttempts(failedAttempts);

        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            lockUser(user);
            throw new LockedException("Account locked due to " + MAX_FAILED_ATTEMPTS + " failed attempts. Please try again later.");
        } else {
            userRepository.save(user);
        }
    }

    private void lockUser(User user) {
        user.setAccountLocked(true);
        user.setLockTime(LocalDateTime.now());
        userRepository.save(user);
    }

    private void unlockUser(User user) {
        user.setAccountLocked(false);
        user.setFailedAttempts(0);
        user.setLockTime(null);
        userRepository.save(user);
    }

    private boolean isLockTimeExpired(User user) {
        if (user.getLockTime() == null) {
            return false;
        }
        long lockTimeInMillis = user.getLockTime().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        long currentTimeInMillis = System.currentTimeMillis();
        return (currentTimeInMillis - lockTimeInMillis) > LOCK_TIME_DURATION;
    }

    private void resetFailedAttempts(User user) {
        if (user.getFailedAttempts() > 0) {
            user.setFailedAttempts(0);
            userRepository.save(user);
        }
    }

    @Transactional
    public UserResponseDto registerUser(UserRequestDto userRequest) {
        if (isUsernameTaken(userRequest.getUsername())) {
            throw new BadRequestException("Username is already taken!");
        }

        if (isEmailInUse(userRequest.getEmail())) {
            throw new BadRequestException("Email is already in use!");
        }

        // Create new user's account
        User user = new User();
        user.setUsername(userRequest.getUsername());
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setEmployeeId(userRequest.getEmployeeId());
        user.setStatus(UserStatus.PENDING_VERIFICATION); // Requires email verification
        user.setFailedAttempts(0);
        user.setAccountLocked(false);

        // Assign default role
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> {
                    log.warn("ROLE_USER not found, creating it");
                    Role role = new Role();
                    role.setName("ROLE_USER");
                    return roleRepository.save(role);
                });

        user.setRoles(new HashSet<>(Collections.singleton(userRole)));

        // Save user
        User savedUser = userRepository.save(user);

        // TODO: Send verification email
        // emailService.sendVerificationEmail(savedUser);

        return userService.convertToDto(savedUser);
    }

    public boolean isEmailInUse(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean isUsernameTaken(String username) {
        return userRepository.existsByUsername(username);
    }

    @Transactional
    public void verifyEmail(String verificationToken) {
        // TODO: Implement email verification logic
    }

    @Transactional
    public void requestPasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("No account found with this email"));

        // TODO: Generate and send password reset token
        // String resetToken = generateResetToken(user);
        // emailService.sendPasswordResetEmail(user, resetToken);
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        // TODO: Validate reset token and update password
        // User user = userRepository.findByResetToken(token)
        //         .orElseThrow(() -> new BadRequestException("Invalid or expired reset token"));

        // if (isTokenExpired(user.getResetTokenExpiry())) {
        //     throw new BadRequestException("Reset token has expired");
        // }

        // user.setPassword(passwordEncoder.encode(newPassword));
        // user.setResetToken(null);
        // user.setResetTokenExpiry(null);
        // userRepository.save(user);
    }
}
