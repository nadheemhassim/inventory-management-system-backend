//package com.example.ims.entity;
//
//import com.example.ims.enums.LedgerType;
//import jakarta.annotation.Nullable;
//import jakarta.persistence.*;
//
//import java.time.LocalDateTime;
//
//@Entity
//public class stock_ledger {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne
//    private Stock stock;
//
//    private LocalDateTime transactionDate;
//
//    @Enumerated(EnumType.STRING)
//    private LedgerType type; // IN / OUT
//
//    private int quantity;
//
//    @Nullable
//    private int balanceAfter; // stock balance AFTER this transaction
//
//    private String referenceType; // GRN / SALES / ISSUE
//    private Long referenceId;
//
//    private String remarks;
//
//
//
//}
