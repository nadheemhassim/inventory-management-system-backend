package com.example.ims.repository;

import com.example.ims.entity.StockLedger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockLedgerRepository extends JpaRepository<StockLedger, Long> {
    List<StockLedger> findByStock_IdOrderByDateAsc(Long stockId);

    List<StockLedger> findByStock_IdOrderByDateDesc(Long stockId);

    List<StockLedger> findAllByOrderByDateDesc();
}
