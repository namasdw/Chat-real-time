package com.mycompany.chatrealtime.repository.file;

import com.mycompany.chatrealtime.entity.file.FileUpload;
import com.mycompany.chatrealtime.entity.file.UploadType;
import com.mycompany.chatrealtime.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileUploadRepository extends JpaRepository<FileUpload, Long> {
    List<FileUpload> findByUser(User user);
    List<FileUpload> findByUserAndUploadType(User user, UploadType uploadType);

    Optional<FileUpload> findTopByUserAndUploadTypeOrderByUploadedAtDesc(User user, UploadType uploadType);

    @Query("SELECT SUM(f.fileSize) FROM FileUpload f WHERE f.user.userId = :userId")
    Long getTotalFileSizeByUser(@Param("userId") Long userId);

    void deleteByUser(User user);

}
