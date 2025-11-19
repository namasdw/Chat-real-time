package com.mycompany.chatrealtime.dto.response;

import com.mycompany.chatrealtime.entity.file.UploadType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResponse {
    private Long fileId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String fileUrl;
    private UploadType uploadType;
    private LocalDateTime uploadedAt;
}
