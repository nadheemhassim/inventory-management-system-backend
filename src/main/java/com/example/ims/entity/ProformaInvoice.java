package com.example.ims.entity;


import com.example.ims.enums.InvoiceStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
public class ProformaInvoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String invoiceNumber;
    private LocalDate invoiceDate;

    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "bank_details_id")
    private BankDetails bankDetails;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("invoice")
    private List<ProformaInvoiceItem> items;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("invoice")
    private List<Payment> payments;

    // ===== FINANCIALS (INVOICE) =====
    // Total value of invoice in main currency (e.g. USD)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;

    @Column(length = 2000)
    private String notes;

    // ===== CHARGES AS SEPARATE VARIABLES =====
    private BigDecimal dutyAmount;      // customs duty
    private BigDecimal freightAmount;   // freight / courier
    private BigDecimal dhlAmount;       // if you want DHL split out
    private BigDecimal handlingAmount;  // handling charges
    private BigDecimal otherCharges;    // any other local costs

    // For tracking amounts paid and total charges
    private BigDecimal totalPaid;       // sum of Payment.amount
    private BigDecimal totalCharges;    // duty + freight + dhl + handling + other
    private BigDecimal landedCost;      // totalAmount + totalCharges

    // ===== DATE MANAGEMENT =====
    private LocalDate shipmentDate;     // date shipped by supplier
    private LocalDate eta;              // estimated time of arrival
    private LocalDate arrivalDate;      // actual arrival date
    private LocalDate clearanceDate;    // date customs cleared

    // === getters & setters (add to what you already have) ===

    public List<Payment> getPayments() {
        return payments;
    }
    public void setPayments(List<Payment> payments) {
        this.payments = payments;
    }

    public BigDecimal getDutyAmount() {
        return dutyAmount;
    }
    public void setDutyAmount(BigDecimal dutyAmount) {
        this.dutyAmount = dutyAmount;
    }

    public BigDecimal getFreightAmount() {
        return freightAmount;
    }
    public void setFreightAmount(BigDecimal freightAmount) {
        this.freightAmount = freightAmount;
    }

    public BigDecimal getDhlAmount() {
        return dhlAmount;
    }
    public void setDhlAmount(BigDecimal dhlAmount) {
        this.dhlAmount = dhlAmount;
    }

    public BigDecimal getHandlingAmount() {
        return handlingAmount;
    }
    public void setHandlingAmount(BigDecimal handlingAmount) {
        this.handlingAmount = handlingAmount;
    }

    public BigDecimal getOtherCharges() {
        return otherCharges;
    }
    public void setOtherCharges(BigDecimal otherCharges) {
        this.otherCharges = otherCharges;
    }

    public BigDecimal getLandedCost() {
        return landedCost;
    }
    public void setLandedCost(BigDecimal landedCost) {
        this.landedCost = landedCost;
    }

    public LocalDate getShipmentDate() {
        return shipmentDate;
    }
    public void setShipmentDate(LocalDate shipmentDate) {
        this.shipmentDate = shipmentDate;
    }

    public LocalDate getEta() {
        return eta;
    }
    public void setEta(LocalDate eta) {
        this.eta = eta;
    }

    public LocalDate getArrivalDate() {
        return arrivalDate;
    }
    public void setArrivalDate(LocalDate arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

    public LocalDate getClearanceDate() {
        return clearanceDate;
    }
    public void setClearanceDate(LocalDate clearanceDate) {
        this.clearanceDate = clearanceDate;
    }


    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public void setTotalPaid(BigDecimal totalPaid) {
        this.totalPaid = totalPaid;
    }

    public void setTotalCharges(BigDecimal totalCharges) {
        this.totalCharges = totalCharges;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public void setBankDetails(BankDetails bankDetails) {
        this.bankDetails = bankDetails;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public List<ProformaInvoiceItem> getItems() {
        return items;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalPaid() {
        return totalPaid;
    }

    public BigDecimal getTotalCharges() {
        return totalCharges;
    }

    public BankDetails getBankDetails() {
        return bankDetails;
    }

    public void setItems(List<ProformaInvoiceItem> items) {
        this.items = items;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
