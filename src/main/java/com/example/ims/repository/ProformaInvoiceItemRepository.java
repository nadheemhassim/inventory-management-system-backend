package com.example.ims.repository;

import com.example.ims.entity.ProformaInvoiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProformaInvoiceItemRepository extends JpaRepository<ProformaInvoiceItem, Long> {
    List<ProformaInvoiceItem> findByInvoiceId(Long invoiceId);

}
