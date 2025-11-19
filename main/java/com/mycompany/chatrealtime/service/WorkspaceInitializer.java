package com.mycompany.chatrealtime.service;

import com.mycompany.chatrealtime.entity.user.*;
import com.mycompany.chatrealtime.entity.workspace.Workspace;
import com.mycompany.chatrealtime.entity.workspace.WorkspaceMember;
import com.mycompany.chatrealtime.entity.workspace.WorkspaceRole;
import com.mycompany.chatrealtime.repository.user.RoleRepository;
import com.mycompany.chatrealtime.repository.user.UserRepository;
import com.mycompany.chatrealtime.repository.workspace.WorkspaceMemberRepository;
import com.mycompany.chatrealtime.repository.workspace.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@Order(1) // Chạy đầu tiên khi app start
@RequiredArgsConstructor
@Slf4j
public class WorkspaceInitializer implements CommandLineRunner {
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Tạo admin user trước
        User admin = initializeDefaultAdmin();

        // Sau đó tạo workspace và assign admin làm owner
        initializeDefaultWorkspace(admin);
    }
    private User initializeDefaultAdmin() {
        // Kiểm tra admin đã tồn tại chưa
        return userRepository.findByUsername("admin").orElseGet(() -> {
            log.info(" Creating default admin user...");

            // Tạo hoặc lấy roles
            Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                    .orElseGet(() -> {
                        Role role = Role.builder().name(RoleName.ROLE_ADMIN).build();
                        return roleRepository.save(role);
                    });

            Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                    .orElseGet(() -> {
                        Role role = Role.builder().name(RoleName.ROLE_USER).build();
                        return roleRepository.save(role);
                    });

            Set<Role> roles = new HashSet<>();
            roles.add(adminRole);
            roles.add(userRole);

            User admin = User.builder()
                    .username("admin")
                    .email("admin@chatapp.com")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("System Administrator")
                    .authProvider(AuthProvider.LOCAL)
                    .isEnabled(true)
                    .status(UserStatus.ONLINE)
                    .roles(roles)
                    .build();

            admin = userRepository.save(admin);
            log.info("✅ Created default admin user: admin / admin123");

            return admin;
        });
    }

    /**
     * Tạo workspace mặc định nếu chưa có
     * Admin user sẽ là OWNER/ADMIN của workspace
     */
    private void initializeDefaultWorkspace(User admin) {
        if (workspaceRepository.findDefaultWorkspace().isEmpty()) {
            log.info("🔧 Creating default workspace...");

            // Tạo workspace
            Workspace workspace = Workspace.builder()
                    .name("Main Workspace")
                    .description("Default workspace created by " + admin.getFullName() +
                            ". This is where everyone collaborates.")
                    .build();

            workspace = workspaceRepository.save(workspace);
            log.info("✅ Created default workspace: Main Workspace (ID: 1)");

            // Thêm admin vào workspace với role ADMIN (người tạo = ADMIN)
            WorkspaceMember adminMember = WorkspaceMember.builder()
                    .workspace(workspace)
                    .user(admin)
                    .role(WorkspaceRole.ADMIN) // ⬅️ ADMIN vì là người tạo
                    .build();

            memberRepository.save(adminMember);
            log.info("✅ Added {} as WORKSPACE ADMIN (creator)", admin.getUsername());
        } else {
            log.info("✅ Default workspace already exists");

            // Verify admin có trong workspace chưa
            Workspace workspace = workspaceRepository.findDefaultWorkspace().get();
            if (!memberRepository.existsByWorkspace_WorkspaceIdAndUser_UserId(
                    workspace.getWorkspaceId(), admin.getUserId())) {

                WorkspaceMember adminMember = WorkspaceMember.builder()
                        .workspace(workspace)
                        .user(admin)
                        .role(WorkspaceRole.ADMIN)
                        .build();

                memberRepository.save(adminMember);
                log.info("✅ Added {} to workspace as ADMIN", admin.getUsername());
            } else {
                log.info("✅ Admin user already in workspace");
            }
        }
    }

}
