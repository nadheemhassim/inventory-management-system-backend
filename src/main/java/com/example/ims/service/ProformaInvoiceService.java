package com.example.ims.service;

import com.example.ims.dto.CostAnalysisDto;
import com.example.ims.dto.ShipmentChargesUpdateRequest;
import com.example.ims.entity.*;
import com.example.ims.enums.InvoiceStatus;
import com.example.ims.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProformaInvoiceService {

    private final ProformaInvoiceRepository invoiceRepo;
    private final SupplierRepository supplierRepo;
    private final ProformaInvoiceItemRepository itemRepo;
    private final BankDetailsRepository bankRepo;
    private final ApprovalAuditRepository auditRepository;
    private final AuditTrailRepository auditTrailRepository;
    private final PaymentRepository paymentRepository;

    public ProformaInvoiceService(
            ProformaInvoiceRepository invoiceRepo,
            SupplierRepository supplierRepo,
            ProformaInvoiceItemRepository itemRepo,
            BankDetailsRepository bankRepo,
            PaymentRepository paymentRepo, ApprovalAuditRepository auditRepository, AuditTrailRepository auditTrailRepository, PaymentRepository paymentRepository
    ) {
        this.invoiceRepo = invoiceRepo;
        this.supplierRepo = supplierRepo;
        this.itemRepo = itemRepo;
        this.bankRepo = bankRepo;
        this.auditRepository = auditRepository;
        this.auditTrailRepository = auditTrailRepository;
        this.paymentRepository = paymentRepository;
    }

    // =========================================================
    // 1️⃣ PROFORMA INVOICE HEADER (TAB 1)
    // =========================================================
    @Transactional
    public ProformaInvoice createInvoiceHeader(
            Long supplierId,
            String invoiceNumber,
            LocalDate invoiceDate,
            String notes
    ) {

        Supplier supplier = supplierRepo.findById(supplierId)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        ProformaInvoice invoice = new ProformaInvoice();
        invoice.setSupplier(supplier);
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setInvoiceDate(invoiceDate);
        invoice.setNotes(notes);

        invoice.setStatus(InvoiceStatus.PENDING_APPROVAL);

        invoice.setTotalAmount(BigDecimal.ZERO);
        invoice.setTotalPaid(BigDecimal.ZERO);
        invoice.setTotalCharges(BigDecimal.ZERO);
        invoice.setLandedCost(BigDecimal.ZERO);

        // initialise charge fields
        invoice.setDutyAmount(BigDecimal.ZERO);
        invoice.setFreightAmount(BigDecimal.ZERO);
        invoice.setDhlAmount(BigDecimal.ZERO);
        invoice.setHandlingAmount(BigDecimal.ZERO);
        invoice.setOtherCharges(BigDecimal.ZERO);

        return invoiceRepo.save(invoice);
    }

    // =========================================================
    // 2️⃣ ITEMS (TAB 2)
    // =========================================================
    @Transactional
    public ProformaInvoiceItem addItem(Long invoiceId, ProformaInvoiceItem item) {

        ProformaInvoice invoice = getInvoice(invoiceId);

        item.setInvoice(invoice);

        // Safety checks
        if (item.getItemNumber() == null || item.getItemNumber().isBlank()) {
            throw new RuntimeException("Item Number is required");
        }

        if (item.getSpecifications() == null || item.getSpecifications().isBlank()) {
            throw new RuntimeException("Item Description is required");
        }


        BigDecimal itemTotal =
                item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        item.setTotalPrice(itemTotal);

        ProformaInvoiceItem savedItem = itemRepo.save(item);

        recalcInvoiceTotal(invoice);

        return savedItem;
    }

    public List<ProformaInvoiceItem> getItems(Long invoiceId) {
        return itemRepo.findByInvoiceId(invoiceId);
    }

    private void recalcInvoiceTotal(ProformaInvoice invoice) {
        BigDecimal total = invoice.getItems().stream()
                .map(ProformaInvoiceItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        invoice.setTotalAmount(total);
        recalcChargesAndLandedCost(invoice);
    }

    // =========================================================
    // 3️⃣ BANK DETAILS (TAB 3)
    // =========================================================
    @Transactional
    public BankDetails saveBankDetails(Long invoiceId, BankDetails bank) {

        ProformaInvoice invoice = getInvoice(invoiceId);

        BankDetails saved = bankRepo.save(bank);
        invoice.setBankDetails(saved);

        return saved;
    }

    // =========================================================
    // 4️⃣ APPROVAL (BOSS)
    // =========================================================
    @Transactional
    public ProformaInvoice approve(Long invoiceId) {

        ProformaInvoice invoice = getInvoice(invoiceId);
        invoice.setStatus(InvoiceStatus.APPROVED);

        return invoice;
    }

    // =========================================================
    // 5️⃣ SHIPMENT + CHARGES (TAB 4)
    // =========================================================
    @Transactional
    public ProformaInvoice updateShipmentAndCharges(
            Long invoiceId,
            ShipmentChargesUpdateRequest req
    ) {

        ProformaInvoice invoice = getInvoice(invoiceId);

        invoice.setDutyAmount(nullSafe(req.getDutyAmount()));
        invoice.setFreightAmount(nullSafe(req.getFreightAmount()));
        invoice.setDhlAmount(nullSafe(req.getDhlAmount()));
        invoice.setHandlingAmount(nullSafe(req.getHandlingAmount()));
        invoice.setOtherCharges(nullSafe(req.getOtherCharges()));

        invoice.setShipmentDate(req.getShipmentDate());
        invoice.setEta(req.getEta());
        invoice.setArrivalDate(req.getArrivalDate());
        invoice.setClearanceDate(req.getClearanceDate());

        recalcChargesAndLandedCost(invoice);

        return invoice;
    }

    // =========================================================
    // 6️⃣ PAYMENTS (TAB 5)
    // =========================================================
    @Transactional
    public Payment addPayment(Long invoiceId, Payment payment) {

        ProformaInvoice invoice = getInvoice(invoiceId);

        if (invoice.getStatus() == InvoiceStatus.PENDING_APPROVAL) {
            throw new RuntimeException("Invoice must be approved before payment.");
        }

        payment.setInvoice(invoice);
        Payment saved = paymentRepository.save(payment);

        BigDecimal totalPaid = paymentRepository.findByInvoice_Id(invoiceId).stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        invoice.setTotalPaid(totalPaid);

//        if (totalPaid.compareTo(invoice.getTotalAmount()) >= 0) {
//            invoice.setStatus(InvoiceStatus.PAID);
//        } else {
//            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
//        }

        // NEW – Correct business logic
        BigDecimal totalPayable = invoice.getLandedCost();

        if (totalPaid.compareTo(totalPayable) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }

        return saved;
    }

    // =========================================================
    // 7️⃣ COST ANALYSIS (READ-ONLY)
    // =========================================================
//    public CostAnalysisDto getCostAnalysis(Long invoiceId) {
//
//        ProformaInvoice invoice = getInvoice(invoiceId);
//
//        CostAnalysisDto dto = new CostAnalysisDto();
//        dto.setInvoiceAmount(invoice.getTotalAmount());
//        dto.setDutyAmount(invoice.getDutyAmount());
//        dto.setFreightAmount(invoice.getFreightAmount());
//        dto.setDhlAmount(invoice.getDhlAmount());
//        dto.setHandlingAmount(invoice.getHandlingAmount());
//        dto.setOtherCharges(invoice.getOtherCharges());
//        dto.setTotalCharges(invoice.getTotalCharges());
//        dto.setLandedCost(invoice.getLandedCost());
//
//        return dto;
//    }

    public CostAnalysisDto getCostAnalysis(Long invoiceId) {

        ProformaInvoice invoice = getInvoice(invoiceId);

        // 🔹 Sum of payments
        BigDecimal paidAmount = paymentRepository.sumPaidAmount(invoiceId);

        if (paidAmount == null) {
            paidAmount = BigDecimal.ZERO;
        }

        BigDecimal landedCost = invoice.getLandedCost();
        BigDecimal balanceAmount = landedCost.subtract(paidAmount);

        CostAnalysisDto dto = new CostAnalysisDto();
        dto.setInvoiceAmount(invoice.getTotalAmount());
        dto.setDutyAmount(invoice.getDutyAmount());
        dto.setFreightAmount(invoice.getFreightAmount());
        dto.setDhlAmount(invoice.getDhlAmount());
        dto.setHandlingAmount(invoice.getHandlingAmount());
        dto.setOtherCharges(invoice.getOtherCharges());
        dto.setTotalCharges(invoice.getTotalCharges());
        dto.setLandedCost(landedCost);

        // ✅ NEW
        dto.setPaidAmount(paidAmount);
        dto.setBalanceAmount(balanceAmount);

        return dto;
    }


    // =========================================================
    // COMMON HELPERS
    // =========================================================
    private ProformaInvoice getInvoice(Long id) {
        return invoiceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Proforma Invoice not found"));
    }

    private void recalcChargesAndLandedCost(ProformaInvoice invoice) {

        BigDecimal totalCharges =
                nullSafe(invoice.getDutyAmount())
                        .add(nullSafe(invoice.getFreightAmount()))
                        .add(nullSafe(invoice.getDhlAmount()))
                        .add(nullSafe(invoice.getHandlingAmount()))
                        .add(nullSafe(invoice.getOtherCharges()));

        invoice.setTotalCharges(totalCharges);
        invoice.setLandedCost(invoice.getTotalAmount().add(totalCharges));
    }

    private BigDecimal nullSafe(BigDecimal val) {
        return val == null ? BigDecimal.ZERO : val;
    }

    public List<ProformaInvoice> getAll() {
        return invoiceRepo.findAll();
    }

    public ProformaInvoice getById(Long id) {
        return invoiceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
    }

    @Transactional
    public ProformaInvoice approve(Long id, String user, String comment) {
        ProformaInvoice invoice = getById(id);

        if (invoice.getStatus() != InvoiceStatus.PENDING_APPROVAL) {
            throw new RuntimeException("Invoice not pending approval");
        }

        invoice.setStatus(InvoiceStatus.APPROVED);

        ApprovalAudit audit = new ApprovalAudit();
        audit.setInvoiceId(id);
        audit.setAction("APPROVED");
        audit.setPerformedBy(user);
        audit.setComment(comment);
        audit.setPerformedAt(LocalDateTime.now());

        auditRepository.save(audit);

        return invoice;
    }

    @Transactional
    public ProformaInvoice reject(Long id, String user, String comment) {
        ProformaInvoice invoice = getById(id);

        invoice.setStatus(InvoiceStatus.DRAFT);

        ApprovalAudit audit = new ApprovalAudit();
        audit.setInvoiceId(id);
        audit.setAction("REJECTED");
        audit.setPerformedBy(user);
        audit.setComment(comment);
        audit.setPerformedAt(LocalDateTime.now());

        auditRepository.save(audit);

        return invoice;
    }

    public List<ApprovalAudit> getAuditTrail(Long invoiceId) {
        return auditRepository.findByInvoiceIdOrderByPerformedAtDesc(invoiceId);
    }

    @Transactional
    public ProformaInvoice markSampleArrived(Long id, String user, String comment) {

        ProformaInvoice invoice = getById(id);

        // ✅ correct business rule
        if (invoice.getStatus() != InvoiceStatus.PAID) {
            throw new RuntimeException("Sample can only be received after full payment");
        }

        invoice.setArrivalDate(LocalDate.now());
        invoice.setStatus(InvoiceStatus.SAMPLE_RECEIVED);

        AuditTrail audit = new AuditTrail();
        audit.setInvoice(invoice);
        audit.setAction("SAMPLE_RECEIVED");
        audit.setPerformedBy(user);
        audit.setPerformedAt(LocalDateTime.now());
        audit.setComment(
                comment != null ? comment : "Sample received"
        );

        auditTrailRepository.save(audit);

        return invoice;
    }


    public List<Payment> getPayments(Long invoiceId) {
        return paymentRepository.findByInvoice_Id(invoiceId);
    }





}
