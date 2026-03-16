package com.example.ims.dto;

import java.math.BigDecimal;

public class RealImportItemDTO {


    private Long itemId;        // if selecting existing
    private String itemCode;    // if creating new
    private String description;

    private int quantity;
    private BigDecimal unitPrice;

    private BigDecimal freightAmount;
    private BigDecimal dutyAmount;
    private BigDecimal handlingAmount;
    private BigDecimal dhlAmount;
    private BigDecimal otherCharges;
    private String barcode;


    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getItemCode() {
        return itemCode;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getDutyAmount() {
        return dutyAmount;
    }

    public BigDecimal getFreightAmount() {
        return freightAmount;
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

    public void setOtherCharges(BigDecimal otherCharges) {
        this.otherCharges = otherCharges;
    }

    public void setFreightAmount(BigDecimal freightAmount) {
        this.freightAmount = freightAmount;
    }

    public void setDutyAmount(BigDecimal dutyAmount) {
        this.dutyAmount = dutyAmount;
    }

    public void setHandlingAmount(BigDecimal handlingAmount) {
        this.handlingAmount = handlingAmount;
    }

    public BigDecimal getDhlAmount() {
        return dhlAmount;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }
}
