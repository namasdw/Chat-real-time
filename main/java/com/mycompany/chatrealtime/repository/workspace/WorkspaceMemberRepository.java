package com.mycompany.chatrealtime.repository.workspace;

import com.mycompany.chatrealtime.entity.workspace.WorkspaceMember;
import com.mycompany.chatrealtime.entity.workspace.WorkspaceRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, Long>{
    // Kiểm tra user có trong workspace không
    boolean existsByWorkspace_WorkspaceIdAndUser_UserId(Long workspaceId, Long userId);

    // Lấy member theo workspace và user
    Optional<WorkspaceMember> findByWorkspace_WorkspaceIdAndUser_UserId(Long workspaceId, Long userId);

    // Lấy tất cả members trong workspace
    List<WorkspaceMember> findByWorkspace_WorkspaceId(Long workspaceId);

    // Lấy members theo role
    List<WorkspaceMember> findByWorkspace_WorkspaceIdAndRole(Long workspaceId, WorkspaceRole role);

    // Đếm số members
    long countByWorkspace_WorkspaceId(Long workspaceId);

    // Xóa member
    void deleteByWorkspace_WorkspaceIdAndUser_UserId(Long workspaceId, Long userId);

}
