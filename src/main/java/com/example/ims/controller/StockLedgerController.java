package com.example.ims.controller;

import com.example.ims.dto.StockLedgerRow;
import com.example.ims.service.RealImportService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class StockLedgerController {

    private final RealImportService realImportService;

    public StockLedgerController(RealImportService realImportService) {
        this.realImportService = realImportService;
    }

    // ✅ GLOBAL STOCK LEDGER (ALL STOCKS)
    @GetMapping("/stock-ledger")
    public List<StockLedgerRow> getAllStockLedger() {
        return realImportService.getAllLedger();
    }
}
