package com.example.ims.dto;

import java.math.BigDecimal;

public class CostAnalysisDto {

    private BigDecimal invoiceAmount;
    private BigDecimal dutyAmount;
    private BigDecimal freightAmount;
    private BigDecimal dhlAmount;
    private BigDecimal handlingAmount;
    private BigDecimal otherCharges;
    private BigDecimal totalCharges;
    private BigDecimal landedCost;
    private BigDecimal paidAmount;
    private BigDecimal balanceAmount;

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

    public void setDhlAmount(BigDecimal dhlAmount) {
        this.dhlAmount = dhlAmount;
    }

    public BigDecimal getHandlingAmount() {
        return handlingAmount;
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

    public BigDecimal getTotalCharges() {
        return totalCharges;
    }

    public void setTotalCharges(BigDecimal totalCharges) {
        this.totalCharges = totalCharges;
    }

    public BigDecimal getLandedCost() {
        return landedCost;
    }

    public void setLandedCost(BigDecimal landedCost) {
        this.landedCost = landedCost;
    }

    public BigDecimal getInvoiceAmount() {
        return invoiceAmount;
    }

    public void setInvoiceAmount(BigDecimal invoiceAmount) {
        this.invoiceAmount = invoiceAmount;
    }

    public BigDecimal getBalanceAmount() {
        return balanceAmount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setBalanceAmount(BigDecimal balanceAmount) {
        this.balanceAmount = balanceAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }


}
