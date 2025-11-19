package com.mycompany.chatrealtime.controller;

import com.mycompany.chatrealtime.dto.request.workspace.InviteToWorkspaceRequest;
import com.mycompany.chatrealtime.dto.response.ApiResponse;
import com.mycompany.chatrealtime.dto.response.workspace.WorkspaceInvitationResponse;
import com.mycompany.chatrealtime.dto.response.workspace.WorkspaceMemberResponse;
import com.mycompany.chatrealtime.dto.response.workspace.WorkspaceResponse;
import com.mycompany.chatrealtime.service.WorkspaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspace")
@RequiredArgsConstructor
public class WorkspaceController {
    private final WorkspaceService workspaceService;

    @GetMapping //LẤY THÔNG TIN WORKSPACE MẶC ĐỊNH
    public ResponseEntity<WorkspaceResponse> getWorkspace() {
        WorkspaceResponse workspace = workspaceService.getDefaultWorkspace();
        return ResponseEntity.ok(workspace);
    }

    @GetMapping("/members") //LẤY DANH SÁCH MEMBERS TRONG WORKSPACE
    public ResponseEntity<List<WorkspaceMemberResponse>> getWorkspaceMembers() {
        List<WorkspaceMemberResponse> members = workspaceService.getWorkspaceMembers(1L);
        return ResponseEntity.ok(members);
    }

    @PostMapping("/invite") //INVITE USER VÀO WORKSPACE
    public ResponseEntity<WorkspaceInvitationResponse> inviteUser(
            Authentication authentication,
            @Valid @RequestBody InviteToWorkspaceRequest request) {
        String username = authentication.getName();
        WorkspaceInvitationResponse invitation = workspaceService.inviteUserToWorkspace(username, request);
        return ResponseEntity.ok(invitation);
    }

    @GetMapping("/invitations/pending") //LẤY PENDING INVITATIONS CỦA USER
    public ResponseEntity<List<WorkspaceInvitationResponse>> getPendingInvitations(
            Authentication authentication) {
        String username = authentication.getName();
        List<WorkspaceInvitationResponse> invitations = workspaceService.getPendingInvitations(username);
        return ResponseEntity.ok(invitations);
    }

    @PostMapping("/invitations/{token}/accept") // ACCEPT INVITATION
    public ResponseEntity<WorkspaceResponse> acceptInvitation(
            Authentication authentication,
            @PathVariable String token) {
        String username = authentication.getName();
        WorkspaceResponse workspace = workspaceService.acceptInvitation(username, token);
        return ResponseEntity.ok(workspace);
    }

    @PostMapping("/invitations/{token}/decline") //DECLINE INVITATION
    public ResponseEntity<ApiResponse> declineInvitation(
            Authentication authentication,
            @PathVariable String token) {
        String username = authentication.getName();
        workspaceService.declineInvitation(username, token);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Invitation declined successfully")
                .build());
    }

    @PostMapping("/leave") //LEAVE WORKSPACE
    public ResponseEntity<ApiResponse> leaveWorkspace(Authentication authentication) {
        String username = authentication.getName();
        workspaceService.leaveWorkspace(username, 1L); // workspace ID = 1 (mặc định)
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("You have left the workspace successfully")
                .build());
    }
}
