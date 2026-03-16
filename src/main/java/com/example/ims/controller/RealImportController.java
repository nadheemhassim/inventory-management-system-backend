package com.example.ims.controller;


import com.example.ims.dto.RealImportItemDTO;
import com.example.ims.entity.*;
import com.example.ims.repository.ItemRepository;
import com.example.ims.repository.RealImportInvoiceRepository;
import com.example.ims.repository.RealImportItemRepository;
import com.example.ims.service.RealImportService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/real-imports")
@CrossOrigin(origins = "http://localhost:3000")
public class RealImportController {
    private final RealImportService service;
    private final ItemRepository itemRepository;
    private final RealImportInvoiceRepository invoiceRepository;
    private final RealImportItemRepository realImportItemRepository;


    public RealImportController(RealImportService service, ItemRepository itemRepository, RealImportInvoiceRepository invoiceRepository, RealImportItemRepository realImportItemRepository) {
        this.service = service;
        this.itemRepository = itemRepository;
        this.invoiceRepository = invoiceRepository;
        this.realImportItemRepository = realImportItemRepository;
    }

    // =====================================================
    // 1️⃣ CREATE INVOICE HEADER
    // =====================================================
    @PostMapping
    public RealImportInvoice createInvoice(
            @RequestParam Long supplierId,
            @RequestParam String invoiceNumber,
            @RequestParam LocalDate invoiceDate
    ) {
        Supplier supplier = new Supplier();
        supplier.setId(supplierId);

        return service.createInvoice(
                supplier,
                invoiceNumber,
                invoiceDate
        );
    }

    // =====================================================
    // 2️⃣ ADD ITEM
    // =====================================================
//    @PostMapping("/{invoiceId}/items")
//    public RealImportItem addItem(
//            @PathVariable Long invoiceId,
//            @RequestBody RealImportItem item
//    ) {
//        return service.addItem(invoiceId, item);
//    }

    // =====================================================
    // 3️⃣ UPDATE CHARGES + CBM
    // =====================================================
//    @PutMapping("/{invoiceId}/charges")
//    public RealImportInvoice updateCharges(
//            @PathVariable Long invoiceId,
//            @RequestParam(required = false) BigDecimal cbm,
//            @RequestParam(required = false) BigDecimal freight,
//            @RequestParam(required = false) BigDecimal duty,
//            @RequestParam(required = false) BigDecimal handling,
//            @RequestParam(required = false) BigDecimal dhl,
//            @RequestParam(required = false) BigDecimal otherCharges
//    ) {
//        return service.updateCharges(
//                invoiceId,
//                cbm,
//                freight,
//                duty,
//                handling,
//                dhl,
//                otherCharges
//        );
//    }

    @PutMapping("/{invoiceId}/charges")
    public RealImportInvoice updateCharges(
            @PathVariable Long invoiceId,

            @RequestParam(required = false) BigDecimal cbm,
            @RequestParam(required = false, name = "freightAmount") BigDecimal freight,
            @RequestParam(required = false, name = "dutyAmount") BigDecimal duty,
            @RequestParam(required = false, name = "handlingAmount") BigDecimal handling,
            @RequestParam(required = false, name = "dhlAmount") BigDecimal dhl,
            @RequestParam(required = false) BigDecimal otherCharges
    ) {
        return service.updateCharges(
                invoiceId,
                cbm,
                freight,
                duty,
                handling,
                dhl,
                otherCharges
        );
    }


    // =====================================================
    // 4️⃣ UPDATE ITEM MARGIN
    // =====================================================
    @PutMapping("/items/{itemId}/margin")
    public RealImportItem updateMargin(
            @PathVariable Long itemId,
            @RequestParam BigDecimal marginPercent
    ) {
        return service.updateMargin(itemId, marginPercent);
    }

    // =====================================================
    // 5️⃣ ADD PAYMENT
    // =====================================================
    @PostMapping("/{invoiceId}/payments")
    public RealImportPayment addPayment(
            @PathVariable Long invoiceId,
            @RequestBody RealImportPayment payment
    ) {
        return service.addPayment(invoiceId, payment);
    }

    // =====================================================
    // 6️⃣ APPROVE INVOICE
    // =====================================================
    @PostMapping("/{invoiceId}/approve")
    public RealImportInvoice approve(
            @PathVariable Long invoiceId,
            @RequestParam String user
    ) {
        return service.approve(invoiceId, user);
    }

    // =====================================================
    // 7️⃣ MARK GOODS RECEIVED
    // =====================================================
    @PostMapping("/{invoiceId}/received")
    public RealImportInvoice markReceived(
            @PathVariable Long invoiceId,
            @RequestParam String user
    ) {
        return service.markReceived(invoiceId, user);
    }

    // =====================================================
    // 8️⃣ GET ALL REAL IMPORTS
    // =====================================================
    @GetMapping
    public List<RealImportInvoice> getAll() {
        return service.getAll();
    }

    // =====================================================
    // 9️⃣ GET ONE REAL IMPORT (FULL DETAILS)
    // =====================================================
    @GetMapping("/{id}")
    public RealImportInvoice getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // =====================================================
    // 🔟 GET PAYMENTS
    // =====================================================
    @GetMapping("/{invoiceId}/payments")
    public List<RealImportPayment> getPayments(@PathVariable Long invoiceId) {
        return service.getPayments(invoiceId);
    }

    // =====================================================
    // 1️⃣1️⃣ GET AUDIT TRAIL
    // =====================================================
    @GetMapping("/{invoiceId}/audit")
    public List<RealImportAudit> getAudit(@PathVariable Long invoiceId) {
        return service.getAudit(invoiceId);
    }

    @PostMapping("/{invoiceId}/items")
    public RealImportItem addItemToInvoice(
            @PathVariable Long invoiceId,
            @RequestBody RealImportItemDTO dto
    ) {
        return service.addItemFromStock(invoiceId, dto);
    }

    @PutMapping("/items/{itemId}/charges")
    public RealImportItem updateItemCharges(
            @PathVariable Long itemId,
            @RequestParam(required = false) BigDecimal freightAmount,
            @RequestParam(required = false) BigDecimal dutyAmount,
            @RequestParam(required = false) BigDecimal handlingAmount,
            @RequestParam(required = false) BigDecimal dhlAmount,
            @RequestParam(required = false) BigDecimal otherCharges
    ) {
        return service.updateItemCharges(
                itemId,
                freightAmount,
                dutyAmount,
                handlingAmount,
                dhlAmount,
                otherCharges
        );
    }




}
