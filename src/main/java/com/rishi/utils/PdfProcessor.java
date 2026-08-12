package com.rishi.utils;

import com.rishi.exceptions.FileProcessingException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Component
public class PdfProcessor {

    public int getPageCount(MultipartFile file) throws FileProcessingException {
        try {
            if (file.getContentType() != null && file.getContentType().equals("application/pdf")) {
                try (PDDocument document = PDDocument.load(file.getInputStream())) {
                    int pageCount = document.getNumberOfPages();
                    if (pageCount <= 0) {
                        throw new FileProcessingException("Could not determine PDF page count for file: " + file.getOriginalFilename());
                    }
                    return pageCount;
                }
            } else if (file.getContentType() != null && file.getContentType().startsWith("image/")) {
                return 1; // Images count as 1 page
            } else {
                return 1; // Default to 1 page for other file types
            }
        } catch (IOException e) {
            throw new FileProcessingException("Error processing file: " + file.getOriginalFilename(), e);
        }
    }

    public boolean isPdfFile(MultipartFile file) {
        return file.getContentType() != null && file.getContentType().equals("application/pdf");
    }

    public boolean isImageFile(MultipartFile file) {
        return file.getContentType() != null && file.getContentType().startsWith("image/");
    }
}