package com.rishi.response;

import com.rishi.request.StudioFileRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResponse {
    private Integer totalPages;
    private List<StudioFileRequest> uploadedFiles;
    private String message;
}