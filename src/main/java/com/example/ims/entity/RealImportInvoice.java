package com.example.ims.entity;

import com.example.ims.enums.InvoiceStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class RealImportInvoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String invoiceNumber;
    private LocalDate invoiceDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    private LocalDate receivedDate;


    // =============================
    // AMOUNTS
    // =============================
    private BigDecimal totalInvoiceAmount = BigDecimal.ZERO;
    private BigDecimal totalCharges = BigDecimal.ZERO;
    private BigDecimal landedCost = BigDecimal.ZERO;
    private BigDecimal totalPaid = BigDecimal.ZERO;

    // =============================
    // SHIPMENT & CHARGES
    // =============================
    private BigDecimal cbm;              // ✅ NEW
    private BigDecimal freightAmount;
    private BigDecimal dutyAmount;
    private BigDecimal handlingAmount;
    private BigDecimal dhlAmount;
    private BigDecimal otherCharges;

    // =============================
    // DATES
    // =============================
    private LocalDate shipmentDate;
    private LocalDate arrivalDate;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;


    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL)
    private List<RealImportItem> items = new ArrayList<>();


    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setLandedCost(BigDecimal landedCost) {
        this.landedCost = landedCost;
    }

    public BigDecimal getLandedCost() {
        return landedCost;
    }

    public void setTotalCharges(BigDecimal totalCharges) {
        this.totalCharges = totalCharges;
    }

    public BigDecimal getTotalCharges() {
        return totalCharges;
    }

    public BigDecimal getDutyAmount() {
        return dutyAmount;
    }

    public BigDecimal getFreightAmount() {
        return freightAmount;
    }

    public BigDecimal getDhlAmount() {
        return dhlAmount;
    }

    public BigDecimal getOtherCharges() {
        return otherCharges;
    }

    public BigDecimal getHandlingAmount() {
        return handlingAmount;
    }

    public void setDhlAmount(BigDecimal dhlAmount) {
        this.dhlAmount = dhlAmount;
    }

    public void setDutyAmount(BigDecimal dutyAmount) {
        this.dutyAmount = dutyAmount;
    }

    public void setOtherCharges(BigDecimal otherCharges) {
        this.otherCharges = otherCharges;
    }

    public void setFreightAmount(BigDecimal freightAmount) {
        this.freightAmount = freightAmount;
    }

    public void setHandlingAmount(BigDecimal handlingAmount) {
        this.handlingAmount = handlingAmount;
    }

    public void setShipmentDate(LocalDate shipmentDate) {
        this.shipmentDate = shipmentDate;
    }

    public void setArrivalDate(LocalDate arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

    public LocalDate getShipmentDate() {
        return shipmentDate;
    }

    public LocalDate getArrivalDate() {
        return arrivalDate;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public void setItems(List<RealImportItem> items) {
        this.items = items;
    }

    public BigDecimal getTotalPaid() {
        return totalPaid;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setTotalPaid(BigDecimal totalPaid) {
        this.totalPaid = totalPaid;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public List<RealImportItem> getItems() {
        return items;
    }

    public BigDecimal getCbm() {
        return cbm;
    }

    public BigDecimal getTotalInvoiceAmount() {
        return totalInvoiceAmount;
    }

    public void setCbm(BigDecimal cbm) {
        this.cbm = cbm;
    }


    public void setTotalInvoiceAmount(BigDecimal totalInvoiceAmount) {
        this.totalInvoiceAmount = totalInvoiceAmount;
    }

    public LocalDate getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(LocalDate receivedDate) {
        this.receivedDate = receivedDate;
    }
}