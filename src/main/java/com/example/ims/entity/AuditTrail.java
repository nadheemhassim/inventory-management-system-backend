package com.example.ims.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class AuditTrail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "invoice_id", nullable = false)
    private ProformaInvoice invoice;

    private String action;          // APPROVED, REJECTED, SAMPLE_RECEIVED
    private String performedBy;     // Manager, Warehouse, Admin
    private LocalDateTime performedAt;

    @Column(length = 1000)
    private String comment;

    // ===== getters & setters =====

    public Long getId() {
        return id;
    }

    public ProformaInvoice getInvoice() {
        return invoice;
    }

    public void setInvoice(ProformaInvoice invoice) {
        this.invoice = invoice;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public LocalDateTime getPerformedAt() {
        return performedAt;
    }

    public void setPerformedAt(LocalDateTime performedAt) {
        this.performedAt = performedAt;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
