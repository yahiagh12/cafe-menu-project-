package com.cafe.menu.repository;

import com.cafe.menu.entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    List<Receipt> findByUserId(Long userId);
    List<Receipt> findByCommandeId(Long commandeId);
}