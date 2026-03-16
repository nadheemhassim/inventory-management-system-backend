package com.example.ims.repository;

import com.example.ims.entity.RealImportAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RealImportAuditRepository  extends JpaRepository<RealImportAudit, Long> {

    List<RealImportAudit> findByInvoice_IdOrderByPerformedAtDesc(Long invoiceId);



}
