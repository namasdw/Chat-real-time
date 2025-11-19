package com.mycompany.chatrealtime.controller;

import com.mycompany.chatrealtime.dto.request.LoginRequest;
import com.mycompany.chatrealtime.dto.request.RefreshTokenRequest;
import com.mycompany.chatrealtime.dto.request.SignupRequest;
import com.mycompany.chatrealtime.dto.response.ApiResponse;
import com.mycompany.chatrealtime.dto.response.JwtAuthenticationResponse;
import com.mycompany.chatrealtime.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        String message = authService.registerUser(signupRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.builder()
                        .success(true)
                        .message(message)
                        .build());
    }

    @PostMapping("/login")
    public ResponseEntity<JwtAuthenticationResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        JwtAuthenticationResponse response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/verify-email")
    public ResponseEntity<ApiResponse> verifyEmail(@RequestParam("token") String token) {
        String message = authService.resendVerificationEmail(token);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(message)
                .build());
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<JwtAuthenticationResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        JwtAuthenticationResponse response = authService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(Authentication authentication) {
        String username = authentication.getName();
        String message = authService.logout(username);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(message)
                .build());
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<ApiResponse> resendVerificationEmail(@RequestParam("email") String email) {
        String message = authService.resendVerificationEmail(email); // kiểm tra email, sinh token mới, gửi mail xác minh lại, rồi trả về message báo kết quả.
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(message)
                .build());
    }

    @GetMapping("/test")
    public ResponseEntity<ApiResponse> testAuth(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Authentication successful!")
                .data("Logged in as: " + authentication.getName())
                .build());
    }

}
