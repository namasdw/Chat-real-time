package com.mycompany.chatrealtime.service;

import com.mycompany.chatrealtime.dto.request.LoginRequest;
import com.mycompany.chatrealtime.dto.request.SignupRequest;
import com.mycompany.chatrealtime.dto.response.JwtAuthenticationResponse;
import com.mycompany.chatrealtime.entity.user.*;
import com.mycompany.chatrealtime.repository.user.RoleRepository;
import com.mycompany.chatrealtime.repository.user.UserRepository;
import com.mycompany.chatrealtime.repository.user.VerificationTokenRepository;
import com.mycompany.chatrealtime.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.mycompany.chatrealtime.exception.BadRequestException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j

public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final VerificationTokenRepository verificationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final EmailService emailService;

    @Transactional
    public String registerUser(SignupRequest signupRequest) {
        if (userRepository.existsByUsername(signupRequest.getUsername())) {
            throw new BadRequestException("Username is already taken!");
        }

        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            throw new BadRequestException("Email address already in use!");
        }

        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("User Role not set."));

        // Tạo new user account
        Set<Role> roles = new HashSet<>();
        roles.add(userRole);

        User user = User.builder()
                .username(signupRequest.getUsername())
                .email(signupRequest.getEmail())
                .password(passwordEncoder.encode(signupRequest.getPassword()))
                .fullName(signupRequest.getFullName())
                .authProvider(AuthProvider.LOCAL)
                .isEnabled(false)
                .roles(roles)
                .build();

        User savedUser = userRepository.save(user);

        //Tạo verification token
        String token = UUID.randomUUID().toString(); //Tạo ra một chuỗi token ngẫu nhiên
        VerificationToken verificationToken = VerificationToken.builder() // tạo một đối tượng VerificationToken mới
                .token(token) //Gán chuỗi token vừa tạo (UUID) cho đối tượng này
                .user(savedUser) //Gán token này thuộc về user vừa đăng ký (để biết ai cần xác minh).
                .expiryDate(LocalDateTime.now().plusHours(24))
                .build();

        verificationTokenRepository.save(verificationToken);

        // Gửi verification email
        emailService.sendVerificationEmail(savedUser.getEmail(), token);
        return "Email verified successfully! You can now login.";
    }

    public JwtAuthenticationResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsernameOrEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String accessToken = tokenProvider.generateAccessToken(authentication);
        String refreshToken = refreshTokenService.createRefreshToken(authentication.getName());

        return JwtAuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .build();
    }

    public JwtAuthenticationResponse refreshToken(String refreshTokenStr) {
        return refreshTokenService.refreshAccessToken(refreshTokenStr);
    }

    @Transactional
    public String logout(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found"));

        refreshTokenService.deleteByUser(user);
        SecurityContextHolder.clearContext();

        return "Logged out successfully!";
    }

    @Transactional
    public String resendVerificationEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found with email: " + email));

        if (user.getIsEnabled()) {
            throw new BadRequestException("User is already verified");
        }

        // xóa tokens cũ
        verificationTokenRepository.deleteByUser(user);

        // tạo token mới
        String token = UUID.randomUUID().toString();
        VerificationToken verificationToken = VerificationToken.builder()
                .token(token)
                .user(user)
                .expiryDate(LocalDateTime.now().plusHours(24))
                .build();

        verificationTokenRepository.save(verificationToken);

        //Gửi verification email
        emailService.sendVerificationEmail(user.getEmail(), token);

        return "Verification email sent successfully!";
    }
}
