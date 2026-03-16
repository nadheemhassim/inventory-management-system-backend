package com.example.ims.service;

import com.example.ims.dto.RealImportItemDTO;
import com.example.ims.dto.StockLedgerRow;
import com.example.ims.entity.*;

import com.example.ims.enums.InvoiceStatus;
import com.example.ims.enums.StockMovementType;
import com.example.ims.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class RealImportService {

    private final RealImportInvoiceRepository invoiceRepo;
    private final RealImportItemRepository itemRepo;
    private final RealImportPaymentRepository paymentRepo;
    private final RealImportAuditRepository auditRepo;
    private final StockRepository stockRepo;
    private final StockIssueRepository stockIssueRepository;
    private final StockLedgerRepository stockLedgerRepo;
    private final ItemRepository itemRepository;


    public RealImportService(
            RealImportInvoiceRepository invoiceRepo,
            RealImportItemRepository itemRepo,
            RealImportPaymentRepository paymentRepo,
            RealImportAuditRepository auditRepo, StockRepository stockRepo, StockIssueRepository stockIssueRepository, StockLedgerRepository stockLedgerRepo, ItemRepository itemRepository
    ) {
        this.invoiceRepo = invoiceRepo;
        this.itemRepo = itemRepo;
        this.paymentRepo = paymentRepo;
        this.auditRepo = auditRepo;
        this.stockRepo = stockRepo;
        this.stockIssueRepository = stockIssueRepository;
        this.stockLedgerRepo = stockLedgerRepo;
        this.itemRepository = itemRepository;
    }

    // =====================================================
    // 1️⃣ CREATE INVOICE HEADER
    // =====================================================
    public RealImportInvoice createInvoice(
            Supplier supplier,
            String invoiceNumber,
            LocalDate invoiceDate
    ) {
        RealImportInvoice invoice = new RealImportInvoice();
        invoice.setSupplier(supplier);
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setInvoiceDate(invoiceDate);
        invoice.setStatus(InvoiceStatus.DRAFT);

        invoice.setTotalInvoiceAmount(BigDecimal.ZERO);
        invoice.setTotalCharges(BigDecimal.ZERO);
        invoice.setLandedCost(BigDecimal.ZERO);
        invoice.setTotalPaid(BigDecimal.ZERO);

        return invoiceRepo.save(invoice);
    }

    // =====================================================
    // 2️⃣ ADD ITEM
    // =====================================================
    public RealImportItem addItem(Long invoiceId, RealImportItem item) {

        RealImportInvoice invoice = getInvoice(invoiceId);
        item.setInvoice(invoice);

        BigDecimal itemTotal =
                item.getUnitPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()));

        item.setItemTotal(itemTotal);
        itemRepo.save(item);

        recalcInvoiceTotal(invoice);
        recalcInvoiceCharges(invoice);

        return item;
    }

    // =====================================================
    // 3️⃣ UPDATE CHARGES + CBM
    // =====================================================
    public RealImportInvoice updateCharges(
            Long invoiceId,
            BigDecimal cbm,
            BigDecimal freight,
            BigDecimal duty,
            BigDecimal handling,
            BigDecimal dhl,
            BigDecimal otherCharges
    ) {
        RealImportInvoice invoice = getInvoice(invoiceId);

        invoice.setCbm(cbm);
        invoice.setFreightAmount(freight);
        invoice.setDutyAmount(duty);
        invoice.setHandlingAmount(handling);
        invoice.setDhlAmount(dhl);
        invoice.setOtherCharges(otherCharges);

        recalcInvoiceCharges(invoice);

        return invoice;
    }

    // =====================================================
    // 4️⃣ APPLY MARGIN
    // =====================================================
    public RealImportItem updateMargin(Long itemId, BigDecimal marginPercent) {

        RealImportItem item = itemRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        item.setMarginPercent(marginPercent);
        applyMargin(item);

        return item;
    }

    // =====================================================
    // 5️⃣ PAYMENTS
    // =====================================================
    public RealImportPayment addPayment(Long invoiceId, RealImportPayment payment) {

        RealImportInvoice invoice = getInvoice(invoiceId);

        payment.setInvoice(invoice);
        paymentRepo.save(payment);

        BigDecimal totalPaid =
                paymentRepo.findByInvoice_Id(invoiceId).stream()
                        .map(RealImportPayment::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        invoice.setTotalPaid(totalPaid);

        if (totalPaid.compareTo(invoice.getLandedCost()) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }

        return payment;
    }

    // =====================================================
    // 6️⃣ APPROVE
    // =====================================================
    public RealImportInvoice approve(Long invoiceId, String user) {

        RealImportInvoice invoice = getInvoice(invoiceId);
        invoice.setStatus(InvoiceStatus.APPROVED);

        logAudit(invoice, "APPROVED", user, "Invoice approved");
        return invoice;
    }

    // =====================================================
    // 7️⃣ MARK RECEIVED
    // =====================================================
//    public RealImportInvoice markReceived(Long invoiceId, String user) {
//
//        RealImportInvoice invoice = getInvoice(invoiceId);
//
//        if (invoice.getStatus() != InvoiceStatus.PAID) {
//            throw new RuntimeException("Invoice must be fully paid");
//        }
//
//        // ✅ CREATE / UPDATE STOCK ENTRIES
//        for (RealImportItem item : invoice.getItems()) {
//
//            if (item.getQuantity() <= 0) continue;
//
//            BigDecimal unitCost =
//                    item.getItemCost()
//                            .divide(
//                                    BigDecimal.valueOf(item.getQuantity()),
//                                    2,
//                                    RoundingMode.HALF_UP
//                            );
//
//            // 🔍 FIND EXISTING STOCK BY DESCRIPTION
//            Stock stock = stockRepo
//                    .findByDescription(item.getDescription())
//                    .orElseGet(Stock::new);
//
//            // IDENTIFIER
//            stock.setDescription(item.getDescription());
//
//            // ➕ ADD QUANTITY (NOT OVERWRITE)
//            int existingQty = stock.getId() == null ? 0 : stock.getQuantity();
//            int newQty = existingQty + item.getQuantity();
//            stock.setQuantity(newQty);
//
//            // 💰 COSTING (Weighted update)
//            stock.setUnitCost(unitCost);
//            stock.setTotalCost(unitCost.multiply(BigDecimal.valueOf(newQty)));
//
//            // META
//            stock.setReference(invoice.getInvoiceNumber());
//            stock.setReceivedDate(LocalDate.now());
//            stock.setSupplier(invoice.getSupplier());
//
//            stockRepo.save(stock);
//        }
//
//        invoice.setReceivedDate(LocalDate.now());
//        invoice.setStatus(InvoiceStatus.RECEIVED);
//
//        logAudit(invoice, "RECEIVED", user, "Goods received");
//
//        return invoice;
//    }



    public RealImportInvoice markReceived(Long invoiceId, String user) {

        RealImportInvoice invoice = getInvoice(invoiceId);

        if (invoice.getStatus() != InvoiceStatus.PAID) {
            throw new RuntimeException("Invoice must be fully paid");
        }

        // ✅ CREATE NEW STOCK BATCH PER ITEM (NO MERGING)
        for (RealImportItem item : invoice.getItems()) {

            if (item.getQuantity() <= 0) continue;

            BigDecimal unitCost =
                    item.getItemCost()
                            .divide(
                                    BigDecimal.valueOf(item.getQuantity()),
                                    2,
                                    RoundingMode.HALF_UP
                            );

            // 🔴 ALWAYS CREATE NEW STOCK RECORD
            Stock stock = new Stock();

            // IDENTIFIER
//            stock.setDescription(item.getDescription());
            stock.setDescription(item.getItem().getDescription());


            // ✅ RECEIVED QTY = ORIGINAL QTY
            stock.setReceivedQuantity(item.getQuantity());   // 🟢 for ledger
            stock.setQuantity(item.getQuantity());           // 🟢 remaining qty for FIFO

            // 💰 COSTING
            stock.setUnitCost(unitCost);
            stock.setTotalCost(
                    unitCost.multiply(BigDecimal.valueOf(item.getQuantity()))
            );

            // META
            stock.setReference(invoice.getInvoiceNumber());
            stock.setReceivedDate(LocalDate.now());
            stock.setSupplier(invoice.getSupplier());

            stockRepo.save(stock);

            // 🔥 LOG IN MOVEMENT
            StockLedger ledger = new StockLedger();
            ledger.setStock(stock);
            ledger.setDate(LocalDate.now());
            ledger.setType(StockMovementType.IN);
            ledger.setQuantity(item.getQuantity());
            ledger.setUnitCost(unitCost);
            ledger.setTotalCost(item.getItemCost());
            ledger.setReference(invoice.getInvoiceNumber());


            stockLedgerRepo.save(ledger);
        }

        invoice.setReceivedDate(LocalDate.now());
        invoice.setStatus(InvoiceStatus.RECEIVED);

        logAudit(invoice, "RECEIVED", user, "Goods received");

        return invoice;
    }



    // =====================================================
    // INTERNAL CALCULATIONS
    // =====================================================
    private void recalcInvoiceTotal(RealImportInvoice invoice) {
        BigDecimal total =
                invoice.getItems().stream()
                        .map(RealImportItem::getItemTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        invoice.setTotalInvoiceAmount(total);
    }

//    private void recalcCharges(RealImportInvoice invoice) {
//        BigDecimal charges =
//                nz(invoice.getCbm())
//                        .add(nz(invoice.getFreightAmount()))
//                        .add(nz(invoice.getDutyAmount()))
//                        .add(nz(invoice.getHandlingAmount()))
//                        .add(nz(invoice.getDhlAmount()))
//                        .add(nz(invoice.getOtherCharges()));
//
//        invoice.setTotalCharges(charges);
//        invoice.setLandedCost(invoice.getTotalInvoiceAmount().add(charges));
//    }



//    private void recalcItemCosts(RealImportInvoice invoice) {
//
//        int totalQty =
//                invoice.getItems().stream()
//                        .mapToInt(RealImportItem::getQuantity)
//                        .sum();
//
//        if (totalQty == 0) return;
//
//        BigDecimal costPerUnit =
//                invoice.getLandedCost()
//                        .divide(BigDecimal.valueOf(totalQty), 2, RoundingMode.HALF_UP);
//
//        for (RealImportItem item : invoice.getItems()) {
//            BigDecimal cost =
//                    costPerUnit.multiply(BigDecimal.valueOf(item.getQuantity()));
//            item.setItemCost(cost);
//            applyMargin(item);
//        }
//    }


    private void recalcInvoiceCharges(RealImportInvoice invoice) {

        BigDecimal totalCharges =
                invoice.getItems().stream()
                        .map(i ->
                                nz(i.getFreightAmount())
                                        .add(nz(i.getDutyAmount()))
                                        .add(nz(i.getHandlingAmount()))
                                        .add(nz(i.getDhlAmount()))
                                        .add(nz(i.getOtherCharges()))
                        )
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        invoice.setTotalCharges(totalCharges);
        invoice.setLandedCost(
                invoice.getTotalInvoiceAmount().add(totalCharges)
        );
    }


    private void applyMargin(RealImportItem item) {
        if (item.getMarginPercent() == null) return;

        BigDecimal margin =
                item.getItemCost()
                        .multiply(item.getMarginPercent())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        item.setSellingPrice(item.getItemCost().add(margin));
    }

    private void logAudit(
            RealImportInvoice invoice,
            String action,
            String user,
            String comment
    ) {
        RealImportAudit audit = new RealImportAudit();
        audit.setInvoice(invoice);
        audit.setAction(action);
        audit.setPerformedBy(user);
        audit.setComment(comment);
        audit.setPerformedAt(LocalDateTime.now());

        auditRepo.save(audit);
    }

    // =====================================================
    // READ OPS
    // =====================================================
    public List<RealImportInvoice> getAll() {
        return invoiceRepo.findAll();
    }

    public RealImportInvoice getById(Long id) {
        return getInvoice(id);
    }

    public List<RealImportPayment> getPayments(Long invoiceId) {
        return paymentRepo.findByInvoice_Id(invoiceId);
    }

    public List<RealImportAudit> getAudit(Long invoiceId) {
        return auditRepo.findByInvoice_IdOrderByPerformedAtDesc(invoiceId);
    }

    // =====================================================
    // HELPERS
    // =====================================================
//    private RealImportInvoice getInvoice(Long id) {
//        return invoiceRepo.findById(id)
//                .orElseThrow(() -> new RuntimeException("Invoice not found"));
//    }

    private BigDecimal nz(BigDecimal val) {
        return val == null ? BigDecimal.ZERO : val;
    }

    @Transactional
    public void issueStock(Long stockId, int issueQty, String reference) {

        Stock stock = stockRepo.findById(stockId)
                .orElseThrow(() -> new RuntimeException("Stock not found"));

        // ✅ qty comes from method parameter
        if (issueQty > stock.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        Stock targetStock = stockRepo.findById(stockId)
                .orElseThrow(() -> new RuntimeException("Stock not found"));

        String description = targetStock.getDescription();


        List<Stock> fifoBatches =
                stockRepo.findByDescriptionOrderByReceivedDateAsc(description);

        int remaining = issueQty;

        for (Stock batch : fifoBatches) {

            if (remaining <= 0) break;
            if (batch.getQuantity() <= 0) continue;

            int issuedFromBatch =
                    Math.min(batch.getQuantity(), remaining);

            BigDecimal unitCost = batch.getUnitCost();
            BigDecimal totalCost =
                    unitCost.multiply(BigDecimal.valueOf(issuedFromBatch));

            // ➖ reduce batch quantity
            batch.setQuantity(batch.getQuantity() - issuedFromBatch);
            batch.setTotalCost(
                    unitCost.multiply(BigDecimal.valueOf(batch.getQuantity()))
            );

            stockRepo.save(batch);

            // ➕ ledger entry
            StockIssue issue = new StockIssue();
            issue.setStock(batch);
            issue.setDescription(batch.getDescription());
            issue.setQuantity(issuedFromBatch);
            issue.setUnitCost(unitCost);
            issue.setTotalCost(totalCost);
            issue.setReference(reference);
            issue.setIssueDate(LocalDate.now());

            stockIssueRepository.save(issue);

            remaining -= issuedFromBatch;

            // 🔥 LOG OUT MOVEMENT
            StockLedger ledger = new StockLedger();
            ledger.setStock(stock);
            ledger.setDate(LocalDate.now());
            ledger.setType(StockMovementType.OUT);
            ledger.setQuantity(issueQty);
            ledger.setUnitCost(unitCost);
            ledger.setTotalCost(totalCost);
            ledger.setReference(reference);

            stockLedgerRepo.save(ledger);
        }

        if (remaining > 0) {
            throw new RuntimeException("Insufficient stock for FIFO issue");
        }
    }


//    public List<StockLedgerRow> getLedger(Long stockId) {
//
//        List<StockLedgerRow> ledger = new ArrayList<>();
//
//        // IN (GRN)
//        stockRepo.findById(stockId).ifPresent(stock -> {
//            StockLedgerRow in = new StockLedgerRow();
//            in.setDate(stock.getReceivedDate());
//            in.setType("IN");
//            in.setQuantity(stock.getReceivedQuantity());
//            in.setUnitCost(stock.getUnitCost());
//            in.setTotalCost(stock.getTotalCost());
//            in.setReference(stock.getReference());
//            ledger.add(in);
//        });
//
//        // OUT (Issues)
//        for (StockIssue issue : stockIssueRepository.findByStock_Id(stockId)) {
//            StockLedgerRow out = new StockLedgerRow();
//            out.setDate(issue.getIssueDate());
//            out.setType("OUT");
//            out.setQuantity(issue.getQuantity());
//            out.setUnitCost(issue.getUnitCost());
//            out.setTotalCost(issue.getTotalCost());
//            out.setReference(issue.getReference());
//            ledger.add(out);
//        }
//
//        ledger.sort(Comparator.comparing(StockLedgerRow::getDate));
//        return ledger;
//    }


//    public List<StockLedgerRow> getLedger(Long stockId) {
//
//        List<StockLedger> entries =
//                stockLedgerRepo.findByStock_IdOrderByDateDesc(stockId);
//
//        return entries.stream().map(e -> {
//            StockLedgerRow row = new StockLedgerRow();
//            row.setDate(e.getDate());
//            row.setType(e.getType().name());
//            row.setQuantity(e.getQuantity());
//            row.setUnitCost(e.getUnitCost());
//            row.setTotalCost(e.getTotalCost());
//            row.setReference(e.getReference());
//            return row;
//        }).toList();
//    }



    public List<StockLedgerRow> getAllLedger() {

        return stockLedgerRepo.findAllByOrderByDateDesc()
                .stream()
                .map(l -> {
                    StockLedgerRow row = new StockLedgerRow();
                    row.setDate(l.getDate());
                    row.setType(l.getType().name());
                    row.setQuantity(l.getQuantity());
                    row.setUnitCost(l.getUnitCost());
                    row.setTotalCost(l.getTotalCost());
                    row.setReference(l.getReference());
                    row.setStockName(
                            l.getStock() != null ? l.getStock().getDescription() : "-"
                    );
                    return row;
                })
                .toList();
    }

    public RealImportInvoice getInvoice(Long id) {
        return invoiceRepo.findByIdWithSupplier(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
    }

    public RealImportItem addItemFromStock(Long invoiceId, RealImportItemDTO dto) {

        RealImportInvoice invoice = getInvoice(invoiceId);

        Item item;

        if (dto.getItemId() != null) {
            item = itemRepository.findById(dto.getItemId())
                    .orElseThrow(() -> new RuntimeException("Item not found"));

            if (dto.getBarcode() != null && !dto.getBarcode().isEmpty()) {
                item.setBarcode(dto.getBarcode());
                itemRepository.save(item);
            }

        } else {
            item = new Item();
            item.setItemCode(dto.getItemCode());
            item.setBarcode(dto.getBarcode());      // 🔥 SAVE BARCODE
            item.setDescription(dto.getDescription());
            item.setStockQty(0);
            itemRepository.save(item);
        }

        RealImportItem rii = new RealImportItem();
        rii.setInvoice(invoice);
        rii.setItem(item);
        rii.setQuantity(dto.getQuantity());
        rii.setUnitPrice(dto.getUnitPrice());

        BigDecimal itemTotal =
                dto.getUnitPrice().multiply(BigDecimal.valueOf(dto.getQuantity()));
        rii.setItemTotal(itemTotal);

        // 🔥 set per-item charges
        rii.setFreightAmount(nz(dto.getFreightAmount()));
        rii.setDutyAmount(nz(dto.getDutyAmount()));
        rii.setHandlingAmount(nz(dto.getHandlingAmount()));
        rii.setDhlAmount(nz(dto.getDhlAmount()));
        rii.setOtherCharges(nz(dto.getOtherCharges()));

        // 🔥 calculate item cost
        BigDecimal charges =
                nz(dto.getFreightAmount())
                        .add(nz(dto.getDutyAmount()))
                        .add(nz(dto.getHandlingAmount()))
                        .add(nz(dto.getDhlAmount()))
                        .add(nz(dto.getOtherCharges()));

        BigDecimal itemCost = itemTotal.add(charges);
        rii.setItemCost(itemCost);

        applyMargin(rii);

        itemRepo.save(rii);

        recalcInvoiceTotal(invoice);
        recalcInvoiceCharges(invoice);

        return rii;
    }

    public RealImportItem updateItemCharges(
            Long itemId,
            BigDecimal freight,
            BigDecimal duty,
            BigDecimal handling,
            BigDecimal dhl,
            BigDecimal other
    ) {
        RealImportItem item = itemRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        item.setFreightAmount(nz(freight));
        item.setDutyAmount(nz(duty));
        item.setHandlingAmount(nz(handling));
        item.setDhlAmount(nz(dhl));
        item.setOtherCharges(nz(other));

        BigDecimal charges =
                nz(freight)
                        .add(nz(duty))
                        .add(nz(handling))
                        .add(nz(dhl))
                        .add(nz(other));

        BigDecimal itemCost = item.getItemTotal().add(charges);
        item.setItemCost(itemCost);

        applyMargin(item);

        recalcInvoiceCharges(item.getInvoice());

        return item;
    }






}
