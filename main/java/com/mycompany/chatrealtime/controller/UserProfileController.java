package com.mycompany.chatrealtime.controller;

import com.mycompany.chatrealtime.dto.request.UpdateProfileRequest;
import com.mycompany.chatrealtime.dto.request.UpdateStatusRequest;
import com.mycompany.chatrealtime.dto.response.ApiResponse;
import com.mycompany.chatrealtime.dto.response.User.OnlineUsersResponse;
import com.mycompany.chatrealtime.dto.response.User.UserProfileResponse;
import com.mycompany.chatrealtime.dto.response.User.UserSummaryResponse;
import com.mycompany.chatrealtime.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserProfileController {
    private final UserProfileService userProfileService;

    //LẤY PROFILE CỦA MÌNH
    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getCurrentUserProfile(Authentication authentication) {
        String username = authentication.getName();
        UserProfileResponse profile = userProfileService.getCurrentUserProfile(username);
        return ResponseEntity.ok(profile);
    }

    //CẬP NHẬT PROFILE
    @PutMapping("/me")
    public ResponseEntity<UserProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {
        String username = authentication.getName();
        UserProfileResponse updatedProfile = userProfileService.updateProfile(username, request);
        return ResponseEntity.ok(updatedProfile);
    }

    //CẬP NHẬT TRẠNG THÁI (ONLINE/OFFLINE/AWAY/DND)
    @PutMapping("/me/status")
    public ResponseEntity<ApiResponse> updateStatus(
            Authentication authentication,
            @Valid @RequestBody UpdateStatusRequest request) {
        String username = authentication.getName();
        userProfileService.updateUserStatus(username, request);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Status updated successfully")
                .build());
    }

    //LẤY PROFILE USER KHÁC THEO USERNAME
    @GetMapping("/username/{username}")
    public ResponseEntity<UserProfileResponse> getUserProfileByUsername(@PathVariable String username) {
        UserProfileResponse profile = userProfileService.getUserProfileByUsername(username);
        return ResponseEntity.ok(profile);
    }

    //LẤY PROFILE USER KHÁC THEO ID
    @GetMapping("/{userId}")
    public ResponseEntity<UserProfileResponse> getUserProfile(@PathVariable Long userId) {
        UserProfileResponse profile = userProfileService.getUserProfile(userId);
        return ResponseEntity.ok(profile);
    }

    //LẤY DANH SÁCH USERS ĐANG ONLINE
    @GetMapping("/online")
    public ResponseEntity<OnlineUsersResponse> getOnlineUsers() {
        List<UserSummaryResponse> onlineUsers = userProfileService.getOnlineUsers();
        Long totalOnline = userProfileService.countOnlineUsers();

        OnlineUsersResponse response = OnlineUsersResponse.builder()
                .totalOnline(totalOnline)
                .users(onlineUsers)
                .build();

        return ResponseEntity.ok(response);
    }

    //KIỂM TRA USER CÓ ONLINE
    @GetMapping("/{userId}/online-status")
    public ResponseEntity<ApiResponse> checkUserOnlineStatus(@PathVariable Long userId) {
        boolean isOnline = userProfileService.isUserOnline(userId);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(isOnline ? "User is online" : "User is offline")
                .data(isOnline)
                .build());
    }

}
