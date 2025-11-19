package com.mycompany.chatrealtime.service;

import com.mycompany.chatrealtime.dto.request.workspace.InviteToWorkspaceRequest;
import com.mycompany.chatrealtime.dto.response.workspace.WorkspaceInvitationResponse;
import com.mycompany.chatrealtime.dto.response.workspace.WorkspaceMemberResponse;
import com.mycompany.chatrealtime.dto.response.workspace.WorkspaceResponse;
import com.mycompany.chatrealtime.entity.user.User;
import com.mycompany.chatrealtime.entity.workspace.*;
import com.mycompany.chatrealtime.exception.BadRequestException;
import com.mycompany.chatrealtime.exception.ResourceNotFoundException;
import com.mycompany.chatrealtime.repository.user.UserRepository;
import com.mycompany.chatrealtime.repository.workspace.WorkspaceInvitationRepository;
import com.mycompany.chatrealtime.repository.workspace.WorkspaceMemberRepository;
import com.mycompany.chatrealtime.repository.workspace.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkspaceService {
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository memberRepository;
    private final WorkspaceInvitationRepository invitationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public WorkspaceResponse getDefaultWorkspace() {
        Workspace workspace = workspaceRepository.findDefaultWorkspace()
                .orElseThrow(() -> new ResourceNotFoundException("Default workspace not found"));

        return mapToWorkspaceResponse(workspace);
    }

    public List<WorkspaceMemberResponse> getWorkspaceMembers(Long workspaceId) {
        if (!workspaceRepository.existsById(workspaceId)) {
            throw new ResourceNotFoundException("Workspace", "id", workspaceId);
        }

        List<WorkspaceMember> members = memberRepository.findByWorkspace_WorkspaceId(workspaceId);
        return members.stream()
                .map(this::mapToMemberResponse)
                .collect(Collectors.toList());
    }

    public boolean isUserInWorkspace(Long workspaceId, Long userId) {
        return memberRepository.existsByWorkspace_WorkspaceIdAndUser_UserId(workspaceId, userId);
    }

    @Transactional
    public WorkspaceInvitationResponse inviteUserToWorkspace(
            String inviterUsername,
            InviteToWorkspaceRequest request) {

        // Lấy inviter
        User inviter = userRepository.findByUsername(inviterUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Lấy workspace mặc định
        Workspace workspace = workspaceRepository.findDefaultWorkspace()
                .orElseThrow(() -> new ResourceNotFoundException("Default workspace not found"));

        // Kiểm tra inviter có trong workspace không
        if (!isUserInWorkspace(workspace.getWorkspaceId(), inviter.getUserId())) {
            throw new BadRequestException("You must be a workspace member to invite others");
        }

        // Kiểm tra email đã được invite chưa
        if (invitationRepository.existsByWorkspace_WorkspaceIdAndInviteeEmailAndStatus(
                workspace.getWorkspaceId(), request.getEmail(), InvitationStatus.PENDING)) {
            throw new BadRequestException("This email already has a pending invitation");
        }

        // Kiểm tra user có tồn tại không
        User inviteeUser = userRepository.findByEmail(request.getEmail()).orElse(null);

        // Nếu user đã tồn tại và đã trong workspace
        if (inviteeUser != null &&
                isUserInWorkspace(workspace.getWorkspaceId(), inviteeUser.getUserId())) {
            throw new BadRequestException("User is already a member of this workspace");
        }

        // Tạo invitation
        String token = UUID.randomUUID().toString();
        WorkspaceInvitation invitation = WorkspaceInvitation.builder()
                .workspace(workspace)
                .inviter(inviter)
                .inviteeEmail(request.getEmail())
                .inviteeUser(inviteeUser)
                .token(token)
                .status(InvitationStatus.PENDING)
                .expiresAt(LocalDateTime.now().plusDays(7)) // 7 ngày
                .build();

        invitation = invitationRepository.save(invitation);

        // Gửi email invitation
        sendInvitationEmail(invitation);
        log.info("User {} invited {} to workspace", inviterUsername, request.getEmail());
        return mapToInvitationResponse(invitation);
    }

    //user đã có account
    @Transactional
    public WorkspaceResponse acceptInvitation(String username, String token) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        WorkspaceInvitation invitation = invitationRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));

        // Validate invitation
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new BadRequestException("This invitation is no longer valid");
        }

        if (invitation.getExpiresAt().isBefore(LocalDateTime.now())) {
            invitation.setStatus(InvitationStatus.EXPIRED);
            invitationRepository.save(invitation);
            throw new BadRequestException("This invitation has expired");
        }

        if (!user.getEmail().equals(invitation.getInviteeEmail())) {
            throw new BadRequestException("This invitation is not for your email address");
        }

        // Kiểm tra đã trong workspace chưa
        if (isUserInWorkspace(invitation.getWorkspace().getWorkspaceId(), user.getUserId())) {
            throw new BadRequestException("You are already a member of this workspace");
        }

        // Thêm user vào workspace
        WorkspaceMember member = WorkspaceMember.builder()
                .workspace(invitation.getWorkspace())
                .user(user)
                .role(WorkspaceRole.MEMBER)
                .build();
        memberRepository.save(member);

        // Update invitation status
        invitation.setStatus(InvitationStatus.ACCEPTED);
        invitationRepository.save(invitation);

        log.info("User {} accepted invitation and joined workspace", username);

        return mapToWorkspaceResponse(invitation.getWorkspace());
    }

    //Leave workspace
    @Transactional
    public void leaveWorkspace(String username, Long workspaceId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!workspaceRepository.existsById(workspaceId)) {
            throw new ResourceNotFoundException("Workspace", "id", workspaceId);
        }

        // Kiểm tra user có trong workspace không
        WorkspaceMember member = memberRepository
                .findByWorkspace_WorkspaceIdAndUser_UserId(workspaceId, user.getUserId())
                .orElseThrow(() -> new BadRequestException("You are not a member of this workspace"));

        // Kiểm tra không phải admin cuối cùng
        if (member.getRole() == WorkspaceRole.ADMIN) {
            long adminCount = memberRepository.findByWorkspace_WorkspaceIdAndRole(
                    workspaceId, WorkspaceRole.ADMIN).size();

            if (adminCount <= 1) {
                throw new BadRequestException(
                        "You cannot leave as you are the last admin. Please assign another admin first.");
            }
        }

        memberRepository.delete(member);
        log.info("User {} left workspace {}", username, workspaceId);
    }

    //Lấy pending invitations của user
    public List<WorkspaceInvitationResponse> getPendingInvitations(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<WorkspaceInvitation> invitations = invitationRepository
                .findByInviteeEmailAndStatus(user.getEmail(), InvitationStatus.PENDING);

        return invitations.stream()
                .filter(inv -> inv.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(this::mapToInvitationResponse)
                .collect(Collectors.toList());
    }

    //Decline invitation
    @Transactional
    public void declineInvitation(String username, String token) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        WorkspaceInvitation invitation = invitationRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));

        if (!user.getEmail().equals(invitation.getInviteeEmail())) {
            throw new BadRequestException("This invitation is not for your email address");
        }

        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new BadRequestException("This invitation is no longer pending");
        }

        invitation.setStatus(InvitationStatus.DECLINED);
        invitationRepository.save(invitation);

        log.info("User {} declined invitation", username);
    }

    //Helper Methods
    private void sendInvitationEmail(WorkspaceInvitation invitation) {
        String invitationUrl = "http://localhost:8080/api/workspace/invitations/" +
                invitation.getToken() + "/accept";

        String emailBody = String.format(
                "Hello,\n\n" +
                        "You have been invited to join '%s' workspace by %s.\n\n" +
                        "Click the link below to accept the invitation:\n%s\n\n" +
                        "This invitation will expire on %s.\n\n" +
                        "Best regards,\nChat Application Team",
                invitation.getWorkspace().getName(),
                invitation.getInviter().getFullName(),
                invitationUrl,
                invitation.getExpiresAt()
        );

        // TODO: Implement actual email sending
        log.info("Invitation email sent to: {}", invitation.getInviteeEmail());
        log.info("Invitation URL: {}", invitationUrl);
    }

    private WorkspaceResponse mapToWorkspaceResponse(Workspace workspace) {
        long memberCount = memberRepository.countByWorkspace_WorkspaceId(workspace.getWorkspaceId());

        return WorkspaceResponse.builder()
                .workspaceId(workspace.getWorkspaceId())
                .name(workspace.getName())
                .description(workspace.getDescription())
                .totalMembers(memberCount)
                .createdAt(workspace.getCreatedAt())
                .updatedAt(workspace.getUpdatedAt())
                .build();
    }

    private WorkspaceMemberResponse mapToMemberResponse(WorkspaceMember member) {
        User user = member.getUser();
        return WorkspaceMemberResponse.builder()
                .memberId(member.getMemberId())
                .userId(user.getUserId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .avatarUrl(user.getAvatarUrl())
                .role(member.getRole())
                .status(user.getStatus())
                .joinedAt(member.getJoinedAt())
                .build();
    }

    private WorkspaceInvitationResponse mapToInvitationResponse(WorkspaceInvitation invitation) {
        return WorkspaceInvitationResponse.builder()
                .invitationId(invitation.getInvitationId())
                .workspaceId(invitation.getWorkspace().getWorkspaceId())
                .workspaceName(invitation.getWorkspace().getName())
                .inviterUsername(invitation.getInviter().getUsername())
                .inviterFullName(invitation.getInviter().getFullName())
                .inviteeEmail(invitation.getInviteeEmail())
                .token(invitation.getToken())
                .status(invitation.getStatus())
                .expiresAt(invitation.getExpiresAt())
                .createdAt(invitation.getCreatedAt())
                .build();
    }
}
