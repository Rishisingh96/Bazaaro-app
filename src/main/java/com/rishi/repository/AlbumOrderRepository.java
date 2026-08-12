package com.rishi.repository;

import com.rishi.domain.AlbumOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlbumOrderRepository extends JpaRepository<AlbumOrder, Long> {
    List<AlbumOrder> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<AlbumOrder> findByIdAndUserId(Long id, Long userId);
}