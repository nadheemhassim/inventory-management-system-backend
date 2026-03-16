package com.example.ims.repository;

import com.example.ims.entity.RealImportPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface RealImportPaymentRepository extends JpaRepository<RealImportPayment, Long> {
    List<RealImportPayment> findByInvoice_Id(Long invoiceId);

    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM RealImportPayment p
        WHERE p.invoice.id = :invoiceId
    """)
    BigDecimal sumPaid(@Param("invoiceId") Long invoiceId);
}
