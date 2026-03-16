package com.example.ims.entity;

import com.example.ims.enums.ChargeType;
import com.example.ims.enums.Currency;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class InvoiceCharge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "invoice_id")
    private ProformaInvoice invoice;

    @Enumerated(EnumType.STRING)
    private ChargeType type;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private Currency currency;

    private LocalDate chargeDate;

    @Column(length = 1000)
    private String remarks;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setType(ChargeType type) {
        this.type = type;
    }

    public ProformaInvoice getInvoice() {
        return invoice;
    }

    public ChargeType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getChargeDate() {
        return chargeDate;
    }

    public Currency getCurrency() {
        return currency;
    }

    public void setInvoice(ProformaInvoice invoice) {
        this.invoice = invoice;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setChargeDate(LocalDate chargeDate) {
        this.chargeDate = chargeDate;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }


    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }


}
