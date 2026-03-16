package com.example.ims.controller;

import com.example.ims.entity.SalesInvoice;
import com.example.ims.enums.PaymentMode;
import com.example.ims.service.CreditSettlementService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/credit")
@CrossOrigin(origins = "http://localhost:3000")
public class CreditSettlementController {
    private final CreditSettlementService service;

    public CreditSettlementController(CreditSettlementService service) {
        this.service = service;
    }

    /* ===============================
       1️⃣ GET OUTSTANDING CREDIT
    =============================== */
    @GetMapping("/outstanding")
    public List<SalesInvoice> outstandingCredits() {
        return service.getOutstandingCredits();
    }

    /* ===============================
       2️⃣ SETTLE CREDIT
    =============================== */
    @PostMapping("/{invoiceId}/settle")
    public SalesInvoice settleCredit(
            @PathVariable Long invoiceId,
            @RequestParam BigDecimal amount,
            @RequestParam PaymentMode mode
    ) {
        return service.settleCredit(invoiceId, amount, mode);
    }
}
