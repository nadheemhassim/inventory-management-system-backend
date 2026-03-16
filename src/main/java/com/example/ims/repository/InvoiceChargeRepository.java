package com.example.ims.repository;

import com.example.ims.entity.InvoiceCharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceChargeRepository extends JpaRepository<InvoiceCharge, Long> {
    List<InvoiceCharge> findByInvoiceId(Long invoiceId);
}
