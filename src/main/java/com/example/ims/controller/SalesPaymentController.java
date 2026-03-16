package com.example.ims.controller;

import com.example.ims.entity.SalesInvoice;
import com.example.ims.enums.PaymentMode;
import com.example.ims.service.SalesPaymentService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/sales-payments")
@CrossOrigin(origins = "http://localhost:3000")
public class SalesPaymentController {

    private final SalesPaymentService service;

    public SalesPaymentController(SalesPaymentService service) {
        this.service = service;
    }

    @PostMapping("/{invoiceId}")
    public SalesInvoice pay(
            @PathVariable Long invoiceId,
            @RequestParam PaymentMode mode,
            @RequestParam BigDecimal amount
    ) {
        return service.makePayment(invoiceId, mode, amount);
    }
}
