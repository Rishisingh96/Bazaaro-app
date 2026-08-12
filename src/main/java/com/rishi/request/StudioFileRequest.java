package com.rishi.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudioFileRequest {
    private String originalName;
    private String filename;
    private String path;
    private Long size;
    private String mimetype;
    private Integer pages;
    private String pdfUrl;
    private String imageUrl;
    private String publicId;
}