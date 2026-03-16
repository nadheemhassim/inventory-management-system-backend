package com.example.ims.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class RealImportAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action;
    private String performedBy;
    private String comment;
    private LocalDateTime performedAt;


    @ManyToOne
    @JoinColumn(name = "invoice_id")
    private RealImportInvoice invoice;


    public RealImportInvoice getInvoice() {
        return invoice;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setInvoice(RealImportInvoice invoice) {
        this.invoice = invoice;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public void setPerformedAt(LocalDateTime performedAt) {
        this.performedAt = performedAt;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public String getComment() {
        return comment;
    }


    public String getAction() {
        return action;
    }

    public LocalDateTime getPerformedAt() {
        return performedAt;
    }


}
