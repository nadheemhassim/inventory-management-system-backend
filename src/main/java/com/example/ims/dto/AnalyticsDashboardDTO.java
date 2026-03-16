package com.example.ims.dto;

import java.math.BigDecimal;

public class AnalyticsDashboardDTO {

    // STOCK
    private int totalStockQty;
    private BigDecimal stockValue;

    // SALES
    private BigDecimal todaySales;
    private BigDecimal monthlySales;

    // PAYMENTS
    private BigDecimal cashTotal;
    private BigDecimal cardTotal;
    private BigDecimal creditOutstanding;

    // DAMAGE
    private BigDecimal totalDamageLoss;

    public BigDecimal getCardTotal() {
        return cardTotal;
    }

    public BigDecimal getCashTotal() {
        return cashTotal;
    }

    public BigDecimal getCreditOutstanding() {
        return creditOutstanding;
    }

    public BigDecimal getMonthlySales() {
        return monthlySales;
    }

    public BigDecimal getStockValue() {
        return stockValue;
    }

    public BigDecimal getTodaySales() {
        return todaySales;
    }

    public BigDecimal getTotalDamageLoss() {
        return totalDamageLoss;
    }

    public int getTotalStockQty() {
        return totalStockQty;
    }

    public void setCardTotal(BigDecimal cardTotal) {
        this.cardTotal = cardTotal;
    }

    public void setCashTotal(BigDecimal cashTotal) {
        this.cashTotal = cashTotal;
    }

    public void setCreditOutstanding(BigDecimal creditOutstanding) {
        this.creditOutstanding = creditOutstanding;
    }

    public void setMonthlySales(BigDecimal monthlySales) {
        this.monthlySales = monthlySales;
    }

    public void setStockValue(BigDecimal stockValue) {
        this.stockValue = stockValue;
    }

    public void setTodaySales(BigDecimal todaySales) {
        this.todaySales = todaySales;
    }

    public void setTotalDamageLoss(BigDecimal totalDamageLoss) {
        this.totalDamageLoss = totalDamageLoss;
    }

    public void setTotalStockQty(int totalStockQty) {
        this.totalStockQty = totalStockQty;
    }


}
