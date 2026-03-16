package com.example.ims.repository;

import com.example.ims.entity.StockIssue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockIssueRepository extends JpaRepository<StockIssue, Long> {
    List<StockIssue> findByStock_Id(Long stockId);
}
