package com.example.ims.repository;

import com.example.ims.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long >{
    // ✅ CORRECT: traverse entity relationship
    List<Payment> findByInvoice_Id(Long invoiceId);

    // ✅ CORRECT: sum payments
    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.invoice.id = :invoiceId
    """)
    BigDecimal sumPaidAmount(@Param("invoiceId") Long invoiceId);




}
