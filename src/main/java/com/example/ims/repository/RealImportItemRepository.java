package com.example.ims.repository;

import com.example.ims.entity.RealImportItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RealImportItemRepository extends JpaRepository<RealImportItem, Long> {
    List<RealImportItem> findByInvoice_Id(Long invoiceId);
}
