package com.mycompany.chatrealtime.service;

import com.mycompany.chatrealtime.dto.request.UpdateProfileRequest;
import com.mycompany.chatrealtime.dto.request.UpdateStatusRequest;
import com.mycompany.chatrealtime.dto.response.User.UserProfileResponse;
import com.mycompany.chatrealtime.dto.response.User.UserSummaryResponse;
import com.mycompany.chatrealtime.entity.user.User;
import com.mycompany.chatrealtime.entity.user.UserPresence;
import com.mycompany.chatrealtime.entity.user.UserStatus;
import com.mycompany.chatrealtime.exception.ResourceNotFoundException;
import com.mycompany.chatrealtime.repository.user.UserPresenceRepository;
import com.mycompany.chatrealtime.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileService {
    private final UserRepository userRepository;
    private final UserPresenceRepository userPresenceRepository;

    //Lấy thông tin profile của user hiện tại
    public UserProfileResponse getCurrentUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return mapToProfileResponse(user);
    }

    //Lấy thông tin profile của user khác theo ID
    public UserProfileResponse getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        return mapToProfileResponse(user);
    }

    //Lấy thông tin profile của user khác theo username
    public UserProfileResponse getUserProfileByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        return mapToProfileResponse(user);
    }

    //Cập nhật profile
    @Transactional
    public UserProfileResponse updateProfile(String username, UpdateProfileRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Update các fields
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getTimezone() != null) {
            user.setTimezone(request.getTimezone());
        }

        User updatedUser = userRepository.save(user);
        log.info("Profile updated for user: {}", username);

        return mapToProfileResponse(updatedUser);
    }

    //Cập nhật avatar URL
    @Transactional
    public UserProfileResponse updateAvatar(String username, String avatarUrl) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setAvatarUrl(avatarUrl);
        User updatedUser = userRepository.save(user);

        log.info("Avatar updated for user: {}", username);
        return mapToProfileResponse(updatedUser);
    }

    //Cập nhật trạng thái online/offline
    @Transactional
    public void updateUserStatus(String username, UpdateStatusRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LocalDateTime now = LocalDateTime.now();

        // Update trạng thái user
        user.setStatus(request.getStatus());
        user.setLastSeen(now);
        userRepository.save(user);

        // Update presence
        UserPresence presence = userPresenceRepository.findByUser_UserId(user.getUserId())
                .orElse(UserPresence.builder()
                        .user(user)
                        .build());

        presence.setStatus(request.getStatus());
        presence.setLastActivity(now);
        userPresenceRepository.save(presence);

        log.info("Status updated for user {}: {}", username, request.getStatus());
    }

    //Set user online (khi login hoặc reconnect)
    @Transactional
    public void setUserOnline(String username, String deviceInfo, String ipAddress) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LocalDateTime now = LocalDateTime.now();

        user.setStatus(UserStatus.ONLINE);
        user.setLastSeen(now);
        userRepository.save(user);

        UserPresence presence = userPresenceRepository.findByUser_UserId(user.getUserId())
                .orElse(UserPresence.builder()
                        .user(user)
                        .build());

        presence.setStatus(UserStatus.ONLINE);
        presence.setLastActivity(now);
        presence.setDeviceInfo(deviceInfo);
        presence.setIpAddress(ipAddress);
        userPresenceRepository.save(presence);

        log.info("User {} is now ONLINE", username);
    }

    //Set user offline (khi logout hoặc disconnect)
    @Transactional
    public void setUserOffline(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LocalDateTime now = LocalDateTime.now();

        user.setStatus(UserStatus.OFFLINE);
        user.setLastSeen(now);
        userRepository.save(user);

        userPresenceRepository.findByUser_UserId(user.getUserId())
                .ifPresent(presence -> {
                    presence.setStatus(UserStatus.OFFLINE);
                    presence.setLastActivity(now);
                    userPresenceRepository.save(presence);
                });

        log.info("User {} is now OFFLINE", username);
    }

    //Lấy danh sách users online
    public List<UserSummaryResponse> getOnlineUsers() {
        List<User> onlineUsers = userRepository.findByStatus(UserStatus.ONLINE);
        return onlineUsers.stream()
                .map(this::mapToSummaryResponse)
                .collect(Collectors.toList());
    }

    //Kiểm tra user có online không
    public boolean isUserOnline(Long userId) {
        return userRepository.findById(userId)
                .map(user -> user.getStatus() == UserStatus.ONLINE)
                .orElse(false);
    }

    //Đếm số user online
    public Long countOnlineUsers() {
        return userRepository.countOnlineUsers();
    }

    // Helper Methods
    private UserProfileResponse mapToProfileResponse(User user) {
        return UserProfileResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .bio(user.getBio())
                .status(user.getStatus())
                .lastSeen(user.getLastSeen())
                .phoneNumber(user.getPhoneNumber())
                .timezone(user.getTimezone())
                .isEnabled(user.getIsEnabled())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .collect(Collectors.toSet()))
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private UserSummaryResponse mapToSummaryResponse(User user) {
        return UserSummaryResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .status(user.getStatus())
                .lastSeen(user.getLastSeen())
                .build();
    }
}
