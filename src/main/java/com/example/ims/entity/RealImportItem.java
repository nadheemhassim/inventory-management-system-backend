package com.example.ims.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
public class RealImportItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    private String itemCode;
//    private String description;

    private int quantity;
    private BigDecimal unitPrice;

    // =============================
    // CALCULATED
    // =============================
    private BigDecimal itemTotal;     // qty × unitPrice
    private BigDecimal itemCost;      // landedCost / totalQty × qty
    private BigDecimal marginPercent;
    private BigDecimal sellingPrice;

    private BigDecimal freightAmount = BigDecimal.ZERO;
    private BigDecimal dutyAmount = BigDecimal.ZERO;
    private BigDecimal handlingAmount = BigDecimal.ZERO;
    private BigDecimal dhlAmount = BigDecimal.ZERO;
    private BigDecimal otherCharges = BigDecimal.ZERO;

    @ManyToOne
    @JoinColumn(name = "invoice_id")
    @JsonIgnore
    private RealImportInvoice invoice;

    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;


    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }


    public void setInvoice(RealImportInvoice invoice) {
        this.invoice = invoice;
    }

//    public void setDescription(String description) {
//        this.description = description;
//    }
//
//    public String getDescription() {
//        return description;
//
//    }

    public BigDecimal getItemCost() {
        return itemCost;
    }

    public BigDecimal getItemTotal() {
        return itemTotal;
    }

    public RealImportInvoice getInvoice() {
        return invoice;
    }

    public BigDecimal getMarginPercent() {
        return marginPercent;
    }

//    public String getItemCode() {
//        return itemCode;
//    }
//
//    public void setItemCode(String itemCode) {
//        this.itemCode = itemCode;
//    }

    public void setItemCost(BigDecimal itemCost) {
        this.itemCost = itemCost;
    }

    public void setItemTotal(BigDecimal itemTotal) {
        this.itemTotal = itemTotal;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }


    public int getQuantity() {
        return quantity;
    }

    public void setMarginPercent(BigDecimal marginPercent) {
        this.marginPercent = marginPercent;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public void setHandlingAmount(BigDecimal handlingAmount) {
        this.handlingAmount = handlingAmount;
    }

    public void setFreightAmount(BigDecimal freightAmount) {
        this.freightAmount = freightAmount;
    }

    public void setOtherCharges(BigDecimal otherCharges) {
        this.otherCharges = otherCharges;
    }

    public void setDutyAmount(BigDecimal dutyAmount) {
        this.dutyAmount = dutyAmount;
    }

    public BigDecimal getHandlingAmount() {
        return handlingAmount;
    }

    public void setDhlAmount(BigDecimal dhlAmount) {
        this.dhlAmount = dhlAmount;
    }

    public BigDecimal getOtherCharges() {
        return otherCharges;
    }

    public BigDecimal getDhlAmount() {
        return dhlAmount;
    }

    public BigDecimal getFreightAmount() {
        return freightAmount;
    }

    public BigDecimal getDutyAmount() {
        return dutyAmount;
    }
}
