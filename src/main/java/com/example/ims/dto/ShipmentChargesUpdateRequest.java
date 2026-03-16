package com.example.ims.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ShipmentChargesUpdateRequest {
    private BigDecimal dutyAmount;
    private BigDecimal freightAmount;
    private BigDecimal dhlAmount;
    private BigDecimal handlingAmount;
    private BigDecimal otherCharges;

    private LocalDate shipmentDate;
    private LocalDate eta;
    private LocalDate arrivalDate;
    private LocalDate clearanceDate;

    public BigDecimal getDhlAmount() {
        return dhlAmount;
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

    public LocalDate getArrivalDate() {
        return arrivalDate;
    }

    public LocalDate getClearanceDate() {
        return clearanceDate;
    }

    public LocalDate getShipmentDate() {
        return shipmentDate;
    }

    public LocalDate getEta() {
        return eta;
    }

    public void setArrivalDate(LocalDate arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

    public void setClearanceDate(LocalDate clearanceDate) {
        this.clearanceDate = clearanceDate;
    }

    public void setDhlAmount(BigDecimal dhlAmount) {
        this.dhlAmount = dhlAmount;
    }

    public void setDutyAmount(BigDecimal dutyAmount) {
        this.dutyAmount = dutyAmount;
    }

    public void setEta(LocalDate eta) {
        this.eta = eta;
    }

    public void setFreightAmount(BigDecimal freightAmount) {
        this.freightAmount = freightAmount;
    }

    public void setOtherCharges(BigDecimal otherCharges) {
        this.otherCharges = otherCharges;
    }

    public void setShipmentDate(LocalDate shipmentDate) {
        this.shipmentDate = shipmentDate;
    }

    public void setHandlingAmount(BigDecimal handlingAmount) {
        this.handlingAmount = handlingAmount;
    }


}
