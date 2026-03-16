package com.example.ims.repository;

import com.example.ims.entity.AuditTrail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditTrailRepository extends JpaRepository<AuditTrail, Long> {
    List<AuditTrail> findByInvoiceIdOrderByPerformedAtDesc(Long invoiceId);


}
