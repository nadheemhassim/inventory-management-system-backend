package com.example.ims.repository;

import com.example.ims.entity.SalesInvoice;
import com.example.ims.enums.InvoiceStatus;
import com.example.ims.enums.SalesInvoiceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface SalesInvoiceRepository extends JpaRepository<SalesInvoice, Long> {
    List<SalesInvoice> findByTypeAndPaidFalse(SalesInvoiceType type);

    List<SalesInvoice> findByStatus(InvoiceStatus status);

    @Query("""
   SELECT s
   FROM SalesInvoice s
   WHERE s.paidAmount < s.grandTotal
""")
    List<SalesInvoice> findOutstandingCredits();

    List<SalesInvoice> findByBalanceAmountGreaterThan(BigDecimal amount);




}
