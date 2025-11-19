package com.mycompany.chatrealtime.repository.workspace;

import com.mycompany.chatrealtime.entity.workspace.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkspaceRepository extends JpaRepository<Workspace, Long>{
    // Lấy workspace mặc định (ID = 1)
    default Optional<Workspace> findDefaultWorkspace() {
        return findById(1L);
    }

}
