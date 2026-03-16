package com.example.ims.repository;

import com.example.ims.entity.ApprovalAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalAuditRepository  extends JpaRepository<ApprovalAudit, Long> {
    List<ApprovalAudit> findByInvoiceIdOrderByPerformedAtDesc(Long invoiceId);

}
