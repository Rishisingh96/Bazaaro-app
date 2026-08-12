package com.rishi.repository;

import com.rishi.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByCategoryId(String categoryId);
    List<Category> findByParentCategoryId(String parentCategoryId);
    List<Category> findByLevel(Integer level);
}