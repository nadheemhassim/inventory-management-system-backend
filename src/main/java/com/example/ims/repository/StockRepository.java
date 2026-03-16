package com.example.ims.repository;

import com.example.ims.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StockRepository  extends JpaRepository<Stock, Long> {

    Optional<Stock> findByDescription(String description);

    List<Stock> findByDescriptionOrderByReceivedDateAsc(String description);
}
