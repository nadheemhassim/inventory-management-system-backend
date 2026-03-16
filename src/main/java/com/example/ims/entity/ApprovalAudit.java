package com.example.ims.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class ApprovalAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long invoiceId;

    private String action; // APPROVED / REJECTED

    private String performedBy; // username / email

    private String comment;

    private LocalDateTime performedAt;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getPerformedAt() {
        return performedAt;
    }

    public Long getInvoiceId() {
        return invoiceId;
    }

    public String getAction() {
        return action;
    }

    public String getComment() {
        return comment;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public void setInvoiceId(Long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public void setPerformedAt(LocalDateTime performedAt) {
        this.performedAt = performedAt;
    }


    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

}
