package com.rishi.controller;

import com.rishi.domain.StudioOrder;
import com.rishi.request.StudioOrderRequest;
import com.rishi.response.FileUploadResponse;
import com.rishi.service.StudioOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/studio/orders")
@RequiredArgsConstructor
public class StudioOrderController {

    private final StudioOrderService studioOrderService;

    @PostMapping("/calculate-pages")
    public ResponseEntity<FileUploadResponse> calculatePages(
            @RequestParam("files") MultipartFile[] files) {
        try {
            FileUploadResponse response = studioOrderService.calculatePagesFromFiles(files);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new FileUploadResponse(0, List.of(), "Error processing files: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createOrder(
            @RequestBody StudioOrderRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = Long.parseLong(userDetails.getUsername());
            StudioOrder order = studioOrderService.createStudioOrder(request, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(order);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<StudioOrder>> getUserOrders(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = Long.parseLong(userDetails.getUsername());
            List<StudioOrder> orders = studioOrderService.getUserStudioOrders(userId);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/admin")
    public ResponseEntity<List<StudioOrder>> getAllOrders() {
        try {
            List<StudioOrder> orders = studioOrderService.getAllStudioOrders();
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = Long.parseLong(userDetails.getUsername());
            StudioOrder order = studioOrderService.getStudioOrderByIdForUser(id, userId);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestParam StudioOrder.OrderStatus status) {
        try {
            StudioOrder order = studioOrderService.updateStudioOrderStatus(id, status);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    private static class ErrorResponse {
        private String message;
    }
}