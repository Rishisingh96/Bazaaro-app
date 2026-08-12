package com.rishi.service;

import com.rishi.domain.StudioOrder;
import com.rishi.request.StudioOrderRequest;
import com.rishi.response.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface StudioOrderService {
    StudioOrder createStudioOrder(StudioOrderRequest request, Long userId) throws Exception;
    List<StudioOrder> getUserStudioOrders(Long userId);
    List<StudioOrder> getAllStudioOrders();
    StudioOrder getStudioOrderByIdForUser(Long id, Long userId) throws Exception;
    StudioOrder updateStudioOrderStatus(Long id, StudioOrder.OrderStatus status) throws Exception;
    FileUploadResponse calculatePagesFromFiles(MultipartFile[] files) throws Exception;
}