package com.lautaro.library.repository;

import com.lautaro.library.model.PurchaseItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PurchaseItemRepository extends JpaRepository<PurchaseItem, Long> {
    Optional<PurchaseItem> findByPurchaseIdAndPostId(Long purchaseId, Long postId);
}
