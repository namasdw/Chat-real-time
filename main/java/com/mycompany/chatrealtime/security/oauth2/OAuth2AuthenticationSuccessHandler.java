package com.mycompany.chatrealtime.security.oauth2;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.chatrealtime.security.jwt.JwtTokenProvider;
import com.mycompany.chatrealtime.service.RefreshTokenService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final ObjectMapper objectMapper;

    @Value("${app.oauth2.authorized-redirect-uri}")
    private String redirectUri;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        OAuth2UserPrincipal principal = (OAuth2UserPrincipal) authentication.getPrincipal();
        String username = principal.getEmail();

        String accessToken = tokenProvider.generateAccessToken(username);
        String refreshToken = refreshTokenService.createRefreshToken(username);

        // ⬇️ THAY ĐỔI: Trả về JSON thay vì redirect
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Login successful!");
        result.put("accessToken", accessToken);
        result.put("refreshToken", refreshToken);
        result.put("tokenType", "Bearer");
        result.put("user", Map.of(
                "email", username,
                "name", principal.getAttributes().get("name")
        ));

        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
