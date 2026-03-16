package com.example.ims.entity;


import com.example.ims.enums.Currency;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "invoice_id")
    private ProformaInvoice invoice;

    private LocalDate paymentDate;

    @Enumerated(EnumType.STRING)
    private Currency currency;

    private BigDecimal amount;

    private String reference; // bank transaction ref, etc.

    @Column(length = 1000)
    private String remarks;

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getRemarks() {
        return remarks;
    }

    public Currency getCurrency() {
        return currency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public ProformaInvoice getInvoice() {
        return invoice;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setInvoice(ProformaInvoice invoice) {
        this.invoice = invoice;
    }

    public Long getId() {
        return id;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }


}
