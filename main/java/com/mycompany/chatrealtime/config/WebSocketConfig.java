package com.mycompany.chatrealtime.config;

import com.mycompany.chatrealtime.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE + 99)
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final JwtTokenProvider tokenProvider;
    private final UserDetailsService userDetailsService;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue");// Enable simple broker cho /topic và /queue
        config.setApplicationDestinationPrefixes("/app"); // messages gửi từ client lên server
        config.setUserDestinationPrefix("/user"); // server gửi message riêng cho từng user
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws") // WebSocket endpoint
                .setAllowedOriginPatterns("*")
                .withSockJS();

        registry.addEndpoint("/ws") // Thêm endpoint không dùng SockJS (cho một số client)
                .setAllowedOriginPatterns("*");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor =
                        MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

                if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                    log.debug("WebSocket CONNECT attempt");

                    String token = null;  // Lấy token từ nhiều nguồn khác nhau

                    String authHeader = accessor.getFirstNativeHeader("Authorization"); // Cách 1: Từ header Authorization
                    if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                        token = authHeader.substring(7);
                        log.debug("Token found in Authorization header");
                    }

                    if (token == null) { // Cách 2: Từ header X-Authorization (backup)
                        String xAuthHeader = accessor.getFirstNativeHeader("X-Authorization");
                        if (StringUtils.hasText(xAuthHeader) && xAuthHeader.startsWith("Bearer ")) {
                            token = xAuthHeader.substring(7);
                            log.debug("Token found in X-Authorization header");
                        }
                    }

                    if (token == null) { // Cách 3: Từ query parameter (cho một số client không support custom headers)
                        token = accessor.getFirstNativeHeader("token");
                        log.debug("Token found in query parameter");
                    }

                    if (token != null && tokenProvider.validateToken(token)) {
                        try {
                            String username = tokenProvider.getUsernameFromToken(token);
                            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                            UsernamePasswordAuthenticationToken authentication =
                                    new UsernamePasswordAuthenticationToken(
                                            userDetails, null, userDetails.getAuthorities());

                            SecurityContextHolder.getContext().setAuthentication(authentication);
                            accessor.setUser(authentication);

                            log.info(" WebSocket connected successfully: {}", username);
                        } catch (Exception e) {
                            log.error(" Error authenticating user: {}", e.getMessage());
                        }
                    } else {
                        log.error(" Invalid or missing token in WebSocket connection");
                    }
                }
                return message;
            }
        });
    }
}
