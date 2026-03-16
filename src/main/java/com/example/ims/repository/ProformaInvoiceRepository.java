package com.example.ims.repository;

import com.example.ims.entity.ProformaInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProformaInvoiceRepository extends JpaRepository<ProformaInvoice, Long> {
    Optional<ProformaInvoice> findByInvoiceNumber(String invoiceNumber);
}
