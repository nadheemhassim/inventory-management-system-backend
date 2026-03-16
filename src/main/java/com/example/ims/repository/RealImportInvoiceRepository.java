package com.example.ims.repository;

import com.example.ims.entity.RealImportInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RealImportInvoiceRepository  extends JpaRepository<RealImportInvoice, Long> {

    @Query("""
SELECT r
FROM RealImportInvoice r
LEFT JOIN FETCH r.supplier
WHERE r.id = :id
""")
    Optional<RealImportInvoice> findByIdWithSupplier(Long id);

}
