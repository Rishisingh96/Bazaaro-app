package com.rishi.service;

import com.rishi.domain.AlbumOrder;
import com.rishi.request.AlbumOrderRequest;

import java.util.List;

public interface AlbumOrderService {
    AlbumOrder createAlbumOrder(AlbumOrderRequest request, Long userId) throws Exception;
    List<AlbumOrder> getUserAlbumOrders(Long userId);
    AlbumOrder getAlbumOrderById(Long id, Long userId) throws Exception;
    AlbumOrder updateAlbumOrder(Long id, AlbumOrderRequest request) throws Exception;
    void deleteAlbumOrder(Long id) throws Exception;
    List<AlbumOrder> getAllAlbumOrders();
}