package com.rishi.service.impl;

import com.rishi.domain.*;
import com.rishi.exceptions.StudioOrderException;
import com.rishi.repository.StudioOrderRepository;
import com.rishi.repository.UserRepository;
import com.rishi.request.*;
import com.rishi.response.FileUploadResponse;
import com.rishi.service.StudioOrderService;
import com.rishi.utils.PdfProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudioOrderServiceImpl implements StudioOrderService {

    private final StudioOrderRepository studioOrderRepository;
    private final UserRepository userRepository;
    private final PdfProcessor pdfProcessor;

    @Override
    public StudioOrder createStudioOrder(StudioOrderRequest request, Long userId) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new StudioOrderException("User not found"));

        // Validate request
        if (request.getServiceType() == null) {
            throw new StudioOrderException("Service type is required");
        }

        if (request.getTotalPrice() == null || request.getTotalPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new StudioOrderException("Invalid total price");
        }

        StudioOrder studioOrder = new StudioOrder();
        studioOrder.setUser(user);
        studioOrder.setServiceType(request.getServiceType());
        studioOrder.setTotalPrice(request.getTotalPrice());
        studioOrder.setStatus(StudioOrder.OrderStatus.PENDING);
        studioOrder.setOrderDateTime(LocalDateTime.now());

        // Build order data based on service type
        switch (request.getServiceType()) {
            case NOTES_PRINTING:
                buildNotesPrintingData(studioOrder, request);
                break;
            case PHOTOCOPY:
                buildPhotocopyData(studioOrder, request);
                break;
            case LAMINATION:
                buildLaminationData(studioOrder, request);
                break;
            case PHOTO_PRINTING:
                buildPhotoPrintingData(studioOrder, request);
                break;
            default:
                throw new StudioOrderException("Invalid service type");
        }

        return studioOrderRepository.save(studioOrder);
    }

    private void buildNotesPrintingData(StudioOrder studioOrder, StudioOrderRequest request) {
        studioOrder.setPrintType(request.getPrintType());
        studioOrder.setTotalPages(request.getTotalPages() != null ? request.getTotalPages() : 0);

        if (request.getFiles() != null) {
            List<StudioFile> files = request.getFiles().stream()
                    .map(this::mapToStudioFile)
                    .collect(Collectors.toList());
            studioOrder.setFiles(files);
        }
    }

    private void buildPhotocopyData(StudioOrder studioOrder, StudioOrderRequest request) {
        studioOrder.setPrintType(request.getPrintType());
        studioOrder.setQuantity(request.getQuantity() != null ? request.getQuantity() : 0);
    }

    private void buildLaminationData(StudioOrder studioOrder, StudioOrderRequest request) {
        studioOrder.setLaminationType(request.getLaminationType());
        studioOrder.setQuantity(request.getQuantity() != null ? request.getQuantity() : 0);
    }

    private void buildPhotoPrintingData(StudioOrder studioOrder, StudioOrderRequest request) {
        if (request.getPhotos() == null || request.getPhotos().isEmpty()) {
            throw new IllegalArgumentException("At least one photo is required for photo printing");
        }

        List<PhotoPrintItem> photos = request.getPhotos().stream()
                .map(this::mapToPhotoPrintItem)
                .collect(Collectors.toList());
        studioOrder.setPhotos(photos);
    }

    private StudioFile mapToStudioFile(StudioFileRequest request) {
        StudioFile file = new StudioFile();
        file.setOriginalName(request.getOriginalName());
        file.setFilename(request.getFilename());
        file.setPath(request.getPath());
        file.setSize(request.getSize());
        file.setMimetype(request.getMimetype());
        file.setPages(request.getPages());
        file.setPdfUrl(request.getPdfUrl());
        file.setImageUrl(request.getImageUrl());
        file.setPublicId(request.getPublicId());
        return file;
    }

    private PhotoPrintItem mapToPhotoPrintItem(PhotoPrintItemRequest request) {
        PhotoPrintItem item = new PhotoPrintItem();
        item.setSize(request.getSize());
        item.setCombo(request.getCombo());
        item.setQuantity(request.getQuantity() != null ? request.getQuantity() : 0);
        item.setPrice(request.getPrice() != null ? request.getPrice() : BigDecimal.ZERO);
        item.setFileName(request.getFileName());
        return item;
    }

    @Override
    public List<StudioOrder> getUserStudioOrders(Long userId) {
        return studioOrderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<StudioOrder> getAllStudioOrders() {
        return studioOrderRepository.findAll();
    }

    @Override
    public StudioOrder getStudioOrderByIdForUser(Long id, Long userId) throws Exception {
        return studioOrderRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new StudioOrderException("Order not found"));
    }

    @Override
    public StudioOrder updateStudioOrderStatus(Long id, StudioOrder.OrderStatus status) throws Exception {
        StudioOrder order = studioOrderRepository.findById(id)
                .orElseThrow(() -> new StudioOrderException("Order not found"));

        order.setStatus(status);
        return studioOrderRepository.save(order);
    }

    @Override
    public FileUploadResponse calculatePagesFromFiles(MultipartFile[] files) throws Exception {
        if (files == null || files.length == 0) {
            return new FileUploadResponse(0, new ArrayList<>(), "No files uploaded");
        }

        int totalPages = 0;
        List<StudioFileRequest> uploadedFiles = new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                int pageCount = pdfProcessor.getPageCount(file);
                totalPages += pageCount;

                StudioFileRequest fileRequest = new StudioFileRequest();
                fileRequest.setOriginalName(file.getOriginalFilename());
                fileRequest.setFilename(file.getOriginalFilename());
                fileRequest.setSize(file.getSize());
                fileRequest.setMimetype(file.getContentType());
                fileRequest.setPages(pageCount);

                uploadedFiles.add(fileRequest);
            } catch (Exception e) {
                throw new Exception("Error processing file: " + file.getOriginalFilename(), e);
            }
        }

        return new FileUploadResponse(totalPages, uploadedFiles, "Files processed successfully");
    }
}