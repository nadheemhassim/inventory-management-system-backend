package com.example.ims.controller;

import com.example.ims.dto.CostAnalysisDto;
import com.example.ims.dto.CreateInvoiceRequest;
import com.example.ims.dto.ShipmentChargesUpdateRequest;
import com.example.ims.entity.*;
import com.example.ims.service.ProformaInvoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proforma-invoices")
@CrossOrigin(origins = "http://localhost:3000")
public class ProformaInvoiceController {

    private final ProformaInvoiceService service;

    public ProformaInvoiceController(ProformaInvoiceService service) {
        this.service = service;
    }

    // HEADER
    @PostMapping
    public ProformaInvoice createHeader(@RequestBody CreateInvoiceRequest req) {
        return service.createInvoiceHeader(
                req.getSupplierId(),
                req.getInvoiceNumber(),
                req.getInvoiceDate(),
                req.getNotes()
        );
    }

    // ITEMS
    @PostMapping("/{id}/items")
    public ProformaInvoiceItem addItem(@PathVariable Long id,
                                       @RequestBody ProformaInvoiceItem item) {
        return service.addItem(id, item);
    }

    @GetMapping("/{id}/items")
    public List<ProformaInvoiceItem> getItems(@PathVariable Long id) {
        return service.getItems(id);
    }

    // BANK
    @PutMapping("/{id}/bank-details")
    public BankDetails saveBank(@PathVariable Long id,
                                @RequestBody BankDetails bank) {
        return service.saveBankDetails(id, bank);
    }

    // APPROVAL
    @PostMapping("/{id}/approve")
    public ProformaInvoice approve(@PathVariable Long id) {
        return service.approve(id);
    }

    // SHIPMENT & CHARGES
    @PutMapping("/{id}/shipment")
    public ProformaInvoice updateShipment(@PathVariable Long id,
                                          @RequestBody ShipmentChargesUpdateRequest req) {
        return service.updateShipmentAndCharges(id, req);
    }

    @PostMapping("/{id}/payments")
    public Payment addPayment(@PathVariable Long id,
                              @RequestBody Payment payment) {
        return service.addPayment(id, payment);
    }

    // COST
    @GetMapping("/{id}/cost-analysis")
    public CostAnalysisDto cost(@PathVariable Long id) {
        return service.getCostAnalysis(id);
    }

    // LIST ALL SAMPLE IMPORTS
    @GetMapping
    public List<ProformaInvoice> getAll() {
        return service.getAll();
    }

    // GET FULL DETAILS OF ONE SAMPLE IMPORT
    @GetMapping("/{id}")
    public ProformaInvoice getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/{id}/audit")
    public List<ApprovalAudit> audit(@PathVariable Long id) {
        return service.getAuditTrail(id);
    }

    @PostMapping("/{id}/sample-received")
    public ProformaInvoice sampleReceived(
            @PathVariable Long id,
            @RequestParam String user,
            @RequestParam(required = false) String comment
    ) {
        return service.markSampleArrived(id, user, comment);
    }

    @GetMapping("/{id}/payments")
    public List<Payment> getPayments(@PathVariable Long id) {
        return service.getPayments(id);
    }

}