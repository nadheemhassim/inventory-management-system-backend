package com.example.ims.controller;

import com.example.ims.entity.SalesInvoice;
import com.example.ims.repository.SalesInvoiceRepository;
import com.example.ims.service.SalesService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/sales")
@CrossOrigin(origins = "http://localhost:3000")
public class SalesController {

    private final SalesService service;
    private final SalesInvoiceRepository invoiceRepo;

    public SalesController(
            SalesService service,
            SalesInvoiceRepository invoiceRepo
    ) {
        this.service = service;
        this.invoiceRepo = invoiceRepo;
    }

    // ===============================
    // CREATE INVOICE
    // ===============================
//    @PostMapping
//    public SalesInvoice create(@RequestBody SalesInvoice invoice) {
//        return service.createInvoice(invoice);
//    }

    @PostMapping
    public SalesInvoice create(
            @RequestBody SalesInvoice invoice,
            @RequestParam(required = false) Long customerId
    ) {
        System.out.println(">>> CUSTOMER ID RECEIVED: " + customerId);
        return service.createInvoice(invoice, customerId);
    }



    // ===============================
    // ADD ITEM
    // ===============================
    @PostMapping("/{invoiceId}/items")
    public SalesInvoice addItem(
            @PathVariable Long invoiceId,
            @RequestParam Long stockId,
            @RequestParam int quantity,
            @RequestParam BigDecimal unitPrice
    ) {
        return service.addItem(invoiceId, stockId, quantity, unitPrice);
    }

    // ===============================
    // ✅ GET INVOICE BY ID (FIXES ERROR)
    // ===============================
    @GetMapping("/{id}")
    public SalesInvoice getById(@PathVariable Long id) {
        return invoiceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Sales invoice not found"));
    }

    // ===============================
    // (OPTIONAL) LIST ALL SALES
    // ===============================
    @GetMapping
    public List<SalesInvoice> getAll() {
        return invoiceRepo.findAll();
    }
}
