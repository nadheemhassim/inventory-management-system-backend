//package com.example.ims.service;
//
//import com.example.ims.dto.AnalyticsDashboardDTO;
//import com.example.ims.entity.GoodsDamage;
//import com.example.ims.entity.SalesInvoice;
//import com.example.ims.entity.Stock;
//import com.example.ims.enums.PaymentMode;
//import com.example.ims.repository.GoodsDamageRepository;
//import com.example.ims.repository.SalesInvoiceRepository;
//import com.example.ims.repository.SalesPaymentRepository;
//import com.example.ims.repository.StockRepository;
//import jakarta.transaction.Transactional;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//
//@Service
//@Transactional
//public class AnalyticsService {
//
//    private final StockRepository stockRepo;
//    private final SalesInvoiceRepository salesRepo;
//    private final GoodsDamageRepository damageRepo;
//    private final SalesPaymentRepository paymentRepo;
//
//    public AnalyticsService(
//            StockRepository stockRepo,
//            SalesInvoiceRepository salesRepo,
//            GoodsDamageRepository damageRepo,
//            SalesPaymentRepository paymentRepo
//    ) {
//        this.stockRepo = stockRepo;
//        this.salesRepo = salesRepo;
//        this.damageRepo = damageRepo;
//        this.paymentRepo = paymentRepo;
//    }
//
//    public AnalyticsDashboardDTO getDashboard() {
//
//        AnalyticsDashboardDTO dto = new AnalyticsDashboardDTO();
//
//        // =========================
//        // STOCK
//        // =========================
//        int qty = stockRepo.findAll()
//                .stream()
//                .mapToInt(Stock::getQuantity)
//                .sum();
//
//        BigDecimal stockValue = stockRepo.findAll()
//                .stream()
//                .map(Stock::getTotalCost)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//        dto.setTotalStockQty(qty);
//        dto.setStockValue(stockValue);
//
//        // =========================
//        // SALES
//        // =========================
//        LocalDate today = LocalDate.now();
//
//        BigDecimal todaySales = salesRepo.findByInvoiceDate(today)
//                .stream()
//                .map(SalesInvoice::getGrandTotal)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//        BigDecimal monthlySales = salesRepo.findByMonth(
//                        today.getYear(),
//                        today.getMonthValue()
//                ).stream()
//                .map(SalesInvoice::getGrandTotal)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//        dto.setTodaySales(todaySales);
//        dto.setMonthlySales(monthlySales);
//
//        // =========================
//        // PAYMENTS
//        // =========================
//        dto.setCashTotal(
//                paymentRepo.sumByMode(PaymentMode.CASH)
//        );
//        dto.setCardTotal(
//                paymentRepo.sumByMode(PaymentMode.CARD)
//        );
//        dto.setCreditOutstanding(
//                salesRepo.sumOutstandingCredit()
//        );
//
//        // =========================
//        // DAMAGE
//        // =========================
//        BigDecimal loss = damageRepo.findAll()
//                .stream()
//                .map(GoodsDamage::getTotalLoss)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//        dto.setTotalDamageLoss(loss);
//
//        return dto;
//    }
//}
