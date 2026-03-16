package com.example.ims.service;

import com.example.ims.entity.Customer;
import com.example.ims.entity.SalesInvoice;
import com.example.ims.entity.SalesItem;
import com.example.ims.entity.Stock;
import com.example.ims.enums.DiscountType;
import com.example.ims.enums.PaymentMode;
import com.example.ims.enums.PaymentStatus;
import com.example.ims.enums.SalesInvoiceType;
import com.example.ims.repository.CustomerRepository;
import com.example.ims.repository.SalesInvoiceRepository;
import com.example.ims.repository.SalesItemRepository;
import com.example.ims.repository.StockRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
@Transactional
public class SalesService {

    private final SalesInvoiceRepository invoiceRepo;
    private final SalesItemRepository itemRepo;
    private final StockRepository stockRepo;
    private final RealImportService realImportService;
    private final CustomerRepository customerRepo;

    public SalesService(
            SalesInvoiceRepository invoiceRepo,
            SalesItemRepository itemRepo,
            StockRepository stockRepo,
            RealImportService realImportService, CustomerRepository customerRepo
    ) {
        this.invoiceRepo = invoiceRepo;
        this.itemRepo = itemRepo;
        this.stockRepo = stockRepo;
        this.realImportService = realImportService;
        this.customerRepo = customerRepo;
    }

    // =====================================================
    // 1️⃣ CREATE SALES INVOICE
    // =====================================================
    public SalesInvoice createInvoice(SalesInvoice invoice,  Long customerId) {

        invoice.setInvoiceDate(LocalDate.now());


        if (customerId != null) {
            Customer customer = customerRepo.findById(customerId)
                    .orElseThrow(() -> new RuntimeException("Customer not found"));
            invoice.setCustomer(customer);
        }

        // Defaults
        invoice.setSubTotal(BigDecimal.ZERO);
        invoice.setDiscountAmount(BigDecimal.ZERO);
        invoice.setTaxAmount(BigDecimal.ZERO);
        invoice.setGrandTotal(BigDecimal.ZERO);

        if (invoice.getTaxRate() == null) {
            invoice.setTaxRate(BigDecimal.ZERO);
        }

        if (invoice.getDiscountType() == null) {
            invoice.setDiscountType(DiscountType.NONE);
        }

        if (invoice.getDiscountValue() == null) {
            invoice.setDiscountValue(BigDecimal.ZERO);
        }

        // 🔴 IMPORTANT PART
        if (invoice.getPaymentMode() == PaymentMode.CREDIT) {
            invoice.setPaymentStatus(PaymentStatus.CREDIT);
        } else {
            invoice.setPaymentStatus(PaymentStatus.PAID);
        }


        return invoiceRepo.save(invoice);
    }

    // =====================================================
    // 2️⃣ ADD ITEM (FIFO / WEIGHTED STOCK OUT)
    // =====================================================
    public SalesInvoice addItem(
            Long invoiceId,
            Long stockId,
            int quantity,
            BigDecimal unitPrice
    ) {
        SalesInvoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        Stock stock = stockRepo.findById(stockId)
                .orElseThrow(() -> new RuntimeException("Stock not found"));

        if (quantity <= 0) {
            throw new RuntimeException("Invalid quantity");
        }

        if (quantity > stock.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid unit price");
        }

        // -----------------------------
        // CREATE SALES ITEM
        // -----------------------------
        SalesItem item = new SalesItem();
        item.setInvoice(invoice);
        item.setStock(stock);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);

        BigDecimal itemTotal =
                unitPrice
                        .multiply(BigDecimal.valueOf(quantity))
                        .setScale(2, RoundingMode.HALF_UP);

        item.setTotal(itemTotal);
        itemRepo.save(item);

        // -----------------------------
        // STOCK ISSUE (FIFO / WEIGHTED)
        // -----------------------------
        realImportService.issueStock(
                stockId,
                quantity,
                invoice.getInvoiceNumber()
        );

        // -----------------------------
        // RECALCULATE INVOICE TOTALS
        // -----------------------------
        recalcTotals(invoice);

        return invoice;
    }

    // =====================================================
    // 3️⃣ RECALCULATE TOTALS (DISCOUNT + TAX LOGIC)
    // =====================================================
    private void recalcTotals(SalesInvoice invoice) {

        // STEP 1: SUBTOTAL
        BigDecimal subTotal = invoice.getItems().stream()
                .map(SalesItem::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        // STEP 2: DISCOUNT
        BigDecimal discount = BigDecimal.ZERO;

        if (invoice.getDiscountType() != null &&
                invoice.getDiscountValue() != null &&
                invoice.getDiscountValue().compareTo(BigDecimal.ZERO) > 0) {

            switch (invoice.getDiscountType()) {

                case PERCENT:
                    discount = subTotal
                            .multiply(invoice.getDiscountValue())
                            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                    break;

                case FIXED:
                    discount = invoice.getDiscountValue();
                    break;

                case NONE:
                default:
                    discount = BigDecimal.ZERO;
            }
        }

        if (discount.compareTo(subTotal) > 0) {
            discount = subTotal;
        }

        BigDecimal discountedTotal =
                subTotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);

        // STEP 3: TAX (ONLY FOR TAX INVOICE)
        BigDecimal tax = BigDecimal.ZERO;

        if (invoice.getType() == SalesInvoiceType.TAX &&
                invoice.getTaxRate() != null &&
                invoice.getTaxRate().compareTo(BigDecimal.ZERO) > 0) {

            tax = discountedTotal
                    .multiply(invoice.getTaxRate())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        // STEP 4: GRAND TOTAL
        BigDecimal grandTotal =
                discountedTotal.add(tax).setScale(2, RoundingMode.HALF_UP);

        // SAVE
        invoice.setSubTotal(subTotal);
        invoice.setDiscountAmount(discount);
        invoice.setTaxAmount(tax);
        invoice.setGrandTotal(grandTotal);

        invoiceRepo.save(invoice);
    }
}
