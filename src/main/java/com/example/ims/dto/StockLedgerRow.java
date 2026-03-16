package com.example.ims.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class StockLedgerRow {
    private LocalDate date;
    private String type; // IN / OUT
    private int quantity;
    private BigDecimal unitCost;
    private BigDecimal totalCost;
    private String reference;
    private String stockName;

    public void setReference(String reference) {
        this.reference = reference;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public String getReference() {
        return reference;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getStockName() {
        return stockName;
    }


    public void setStockName(String stockName) {
        this.stockName = stockName;
    }
}
