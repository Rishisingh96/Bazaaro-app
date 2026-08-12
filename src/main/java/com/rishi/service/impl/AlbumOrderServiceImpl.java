package com.rishi.service.impl;

import com.rishi.domain.Album;
import com.rishi.domain.AlbumOrder;
import com.rishi.domain.User;
import com.rishi.exceptions.AlbumException;
import com.rishi.repository.AlbumOrderRepository;
import com.rishi.repository.AlbumRepository;
import com.rishi.repository.UserRepository;
import com.rishi.request.AlbumOrderRequest;
import com.rishi.service.AlbumOrderService;
import com.rishi.utils.AlbumCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlbumOrderServiceImpl implements AlbumOrderService {

    private final AlbumOrderRepository albumOrderRepository;
    private final AlbumRepository albumRepository;
    private final UserRepository userRepository;
    private final AlbumCalculator albumCalculator;

    @Override
    public AlbumOrder createAlbumOrder(AlbumOrderRequest request, Long userId) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AlbumException("User not found"));

        Album album = albumRepository.findById(request.getAlbumId())
                .orElseThrow(() -> new AlbumException("Album not found"));

        if (request.getImages() == null || request.getImages().isEmpty()) {
            throw new AlbumException("At least one image is required");
        }

        int totalImages = request.getImages().size();

        var calculation = albumCalculator.calculateSheetsAndPrice(
                totalImages,
                album.getImagesPerSheet(),
                album.getPricePerSheet()
        );

        AlbumOrder albumOrder = new AlbumOrder();
        albumOrder.setAlbum(album);
        albumOrder.setUser(user);
        albumOrder.setImages(request.getImages());
        albumOrder.setTotalImages(totalImages);
        albumOrder.setSheets(calculation.getSheets());
        albumOrder.setPricePerSheet(calculation.getPricePerSheet());
        albumOrder.setTotalPrice(calculation.getTotalPrice());

        return albumOrderRepository.save(albumOrder);
    }

    @Override
    public List<AlbumOrder> getUserAlbumOrders(Long userId) {
        return albumOrderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public AlbumOrder getAlbumOrderById(Long id, Long userId) throws Exception {
        return albumOrderRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new AlbumException("Album order not found"));
    }

    @Override
    public AlbumOrder updateAlbumOrder(Long id, AlbumOrderRequest request) throws Exception {
        AlbumOrder existingOrder = albumOrderRepository.findById(id)
                .orElseThrow(() -> new AlbumException("Album order not found"));

        if (request.getImages() != null && !request.getImages().isEmpty()) {
            Album album = existingOrder.getAlbum();
            int totalImages = request.getImages().size();

            var calculation = albumCalculator.calculateSheetsAndPrice(
                    totalImages,
                    album.getImagesPerSheet(),
                    album.getPricePerSheet()
            );

            existingOrder.setImages(request.getImages());
            existingOrder.setTotalImages(totalImages);
            existingOrder.setSheets(calculation.getSheets());
            existingOrder.setPricePerSheet(calculation.getPricePerSheet());
            existingOrder.setTotalPrice(calculation.getTotalPrice());
        }

        return albumOrderRepository.save(existingOrder);
    }

    @Override
    public void deleteAlbumOrder(Long id) throws Exception {
        AlbumOrder order = albumOrderRepository.findById(id)
                .orElseThrow(() -> new AlbumException("Album order not found"));
        albumOrderRepository.delete(order);
    }

    @Override
    public List<AlbumOrder> getAllAlbumOrders() {
        return albumOrderRepository.findAll();
    }
}