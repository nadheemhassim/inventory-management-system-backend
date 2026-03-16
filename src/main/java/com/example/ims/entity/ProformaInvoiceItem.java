package com.example.ims.entity;

import com.example.ims.enums.Currency;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
public class ProformaInvoiceItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String itemNumber;

    @Column(length = 1000)
    private String specifications;

    // Could store URL or path to image
    private String photoUrl;

    @Enumerated(EnumType.STRING)
    private Currency currency;

    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal totalPrice;   // unitPrice * quantity

    @ManyToOne
    @JoinColumn(name = "invoice_id")
    private ProformaInvoice invoice;


    public ProformaInvoice getInvoice() {
        return invoice;
    }

    public Currency getCurrency() {
        return currency;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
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

    public Integer getQuantity() {
        return quantity;
    }


    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getItemNumber() {
        return itemNumber;
    }

    public void setItemNumber(String itemNumber) {
        this.itemNumber = itemNumber;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public String getSpecifications() {
        return specifications;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public void setSpecifications(String specifications) {
        this.specifications = specifications;
    }


}
