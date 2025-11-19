package com.mycompany.chatrealtime.service;

import com.mycompany.chatrealtime.dto.response.JwtAuthenticationResponse;
import com.mycompany.chatrealtime.entity.user.RefreshToken;
import com.mycompany.chatrealtime.entity.user.User;
import com.mycompany.chatrealtime.repository.user.RefreshTokenRepository;
import com.mycompany.chatrealtime.repository.user.UserRepository;
import com.mycompany.chatrealtime.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import com.mycompany.chatrealtime.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtTokenProvider tokenProvider;

    @Value("${app.jwt.refresh-token-expiration-ms}")
    private long refreshTokenExpirationMs;

    @Transactional
    public String createRefreshToken(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found with username: " + username));

        // Delete old refresh tokens for this user (optional - for single device login)
        // refreshTokenRepository.deleteByUser(user);

        String tokenValue = UUID.randomUUID().toString();

        RefreshToken refreshToken = RefreshToken.builder()
                .token(tokenValue)
                .user(user)
                .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenExpirationMs / 1000))
                .build();

        refreshTokenRepository.save(refreshToken);

        return tokenValue; //Trả về chuỗi token UUID (refresh token) cho AuthService rồi gói chung với access token trong response trả về client.
    }
    @Transactional
    public JwtAuthenticationResponse refreshAccessToken(String refreshTokenStr) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));

        // kiểm tra token hết hạn hay chưa
        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new BadRequestException("Refresh token has expired. Please login again.");
        }

        User user = refreshToken.getUser();

        // tạo access token mới
        String newAccessToken = tokenProvider.generateAccessToken(user.getUsername());

        // tạo refresh token mới
        refreshTokenRepository.delete(refreshToken);
        String newRefreshToken = createRefreshToken(user.getUsername());

        return JwtAuthenticationResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .build();
    }

    @Transactional
    public void deleteByUser(User user) {
        refreshTokenRepository.deleteByUser(user);
    }

    @Transactional
    public void deleteExpiredTokens() {
        refreshTokenRepository.deleteByExpiryDateBefore(LocalDateTime.now());
    }

    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(token);
            throw new BadRequestException("Refresh token was expired. Please make a new signin request");
        }
        return token;
    }
}
