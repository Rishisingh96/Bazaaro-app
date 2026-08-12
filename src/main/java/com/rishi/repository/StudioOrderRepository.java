package com.rishi.repository;

import com.rishi.domain.StudioOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudioOrderRepository extends JpaRepository<StudioOrder, Long> {
    List<StudioOrder> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<StudioOrder> findByStatusOrderByCreatedAtDesc(StudioOrder.OrderStatus status);
    Optional<StudioOrder> findByIdAndUserId(Long id, Long userId);
}