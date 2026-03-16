package com.example.ims.service;

import com.example.ims.entity.SalesInvoice;
import com.example.ims.entity.SalesPayment;
import com.example.ims.enums.InvoiceStatus;
import com.example.ims.enums.PaymentMode;
import com.example.ims.repository.SalesInvoiceRepository;
import com.example.ims.repository.SalesPaymentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CreditSettlementService {

    private final SalesInvoiceRepository invoiceRepo;

    public CreditSettlementService(SalesInvoiceRepository invoiceRepo) {
        this.invoiceRepo = invoiceRepo;
    }

    /* ===============================
       GET OUTSTANDING CREDIT
    =============================== */

    public List<SalesInvoice> getOutstandingCredits() {
        return invoiceRepo.findByBalanceAmountGreaterThan(BigDecimal.ZERO);
    }

    /* ===============================
       SETTLE CREDIT
    =============================== */
    public SalesInvoice settleCredit(Long invoiceId,
                                     java.math.BigDecimal amount,
                                     com.example.ims.enums.PaymentMode mode) {

        SalesInvoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

//        invoice.setPaidAmount(invoice.getPaidAmount().add(amount));

        invoice.setPaidAmount(invoice.getPaidAmount().add(amount));

        BigDecimal balance = invoice.getGrandTotal().subtract(invoice.getPaidAmount());
        invoice.setBalanceAmount(balance);

        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        }

        if (invoice.getPaidAmount().compareTo(invoice.getGrandTotal()) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        }

        return invoiceRepo.save(invoice);
    }

}
