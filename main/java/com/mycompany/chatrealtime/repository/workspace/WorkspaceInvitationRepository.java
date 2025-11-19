package com.mycompany.chatrealtime.repository.workspace;

import com.mycompany.chatrealtime.entity.workspace.InvitationStatus;
import com.mycompany.chatrealtime.entity.workspace.WorkspaceInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Repository
public interface WorkspaceInvitationRepository extends JpaRepository<WorkspaceInvitation, Long>{
    // Tìm invitation theo token
    Optional<WorkspaceInvitation> findByToken(String token);

    // Lấy pending invitations của workspace
    List<WorkspaceInvitation> findByWorkspace_WorkspaceIdAndStatus(Long workspaceId, InvitationStatus status);

    // Lấy invitations theo email
    List<WorkspaceInvitation> findByInviteeEmailAndStatus(String email, InvitationStatus status);

    // Kiểm tra email đã được invite chưa
    boolean existsByWorkspace_WorkspaceIdAndInviteeEmailAndStatus(
            Long workspaceId, String email, InvitationStatus status);

    // Xóa expired invitations
    void deleteByExpiresAtBeforeAndStatus(LocalDateTime expiryDate, InvitationStatus status);

}
