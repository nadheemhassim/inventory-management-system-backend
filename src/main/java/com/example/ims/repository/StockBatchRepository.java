package com.example.ims.repository;

import com.example.ims.entity.StockBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface StockBatchRepository extends JpaRepository<StockBatch, Long> {
    List<StockBatch> findByDescriptionOrderByReceivedDateAsc(String description);

    @Query("""
        SELECT COALESCE(SUM(b.remainingQty),0)
        FROM StockBatch b
        WHERE b.description = :description
    """)
    int totalQty(String description);

    @Query("""
        SELECT COALESCE(SUM(b.remainingQty * b.unitCost),0)
        FROM StockBatch b
        WHERE b.description = :description
    """)
    BigDecimal totalValue(String description);
}
