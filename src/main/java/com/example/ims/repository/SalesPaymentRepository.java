package com.example.ims.repository;

import com.example.ims.entity.SalesPayment;
import com.example.ims.enums.PaymentMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface SalesPaymentRepository extends JpaRepository<SalesPayment, Long> {
    List<SalesPayment> findByInvoice_Id(Long invoiceId);

    @Query("""
SELECT COALESCE(SUM(p.amount),0)
FROM SalesPayment p
WHERE p.mode = :mode
""")
    BigDecimal sumByMode(PaymentMode mode);


}
