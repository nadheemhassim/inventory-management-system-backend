package com.example.ims.service;

import com.example.ims.entity.SalesInvoice;
import com.example.ims.entity.SalesPayment;
import com.example.ims.enums.PaymentMode;
import com.example.ims.enums.PaymentStatus;
import com.example.ims.repository.SalesInvoiceRepository;
import com.example.ims.repository.SalesPaymentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@Transactional
public class SalesPaymentService {
    private final SalesInvoiceRepository invoiceRepo;
    private final SalesPaymentRepository paymentRepo;

    public SalesPaymentService(
            SalesInvoiceRepository invoiceRepo,
            SalesPaymentRepository paymentRepo
    ) {
        this.invoiceRepo = invoiceRepo;
        this.paymentRepo = paymentRepo;
    }

    public SalesInvoice makePayment(
            Long invoiceId,
            PaymentMode mode,
            BigDecimal amount
    ) {
        SalesInvoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        // CREDIT = no immediate payment
        if (mode == PaymentMode.CREDIT) {
            invoice.setPaid(false);
            return invoiceRepo.save(invoice);
        }

        // SAVE PAYMENT
        SalesPayment payment = new SalesPayment();
        payment.setInvoice(invoice);
        payment.setMode(mode);
        payment.setAmount(amount);
        payment.setPaymentDate(LocalDate.now());
        paymentRepo.save(payment);

        // CHECK PAYMENT COMPLETION
        if (amount.compareTo(invoice.getGrandTotal()) >= 0) {
            invoice.setPaid(true);
        }

        invoice.setPaymentStatus(PaymentStatus.PAID);

        return invoiceRepo.save(invoice);
    }
}
