package com.example.ims.controller;

import com.example.ims.dto.StockLedgerRow;
import com.example.ims.entity.Stock;
import com.example.ims.entity.StockLedger;
import com.example.ims.repository.StockLedgerRepository;
import com.example.ims.repository.StockRepository;
import com.example.ims.service.RealImportService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
@CrossOrigin(origins = "http://localhost:3000")
public class StockController {
    private final StockRepository stockRepo;
    private final RealImportService realImportService;
    private final StockLedgerRepository stockLedgerRepo;

    public StockController(StockRepository stockRepo, RealImportService realImportService, StockLedgerRepository stockLedgerRepo) {
        this.stockRepo = stockRepo;
        this.realImportService = realImportService;
        this.stockLedgerRepo = stockLedgerRepo;
    }

    // ✅ GET ALL STOCK
    @GetMapping
    public List<Stock> getAllStock() {
        return stockRepo.findAll();
    }

    @PostMapping("{stockId}/issue")
    @CrossOrigin(origins = "http://localhost:3000")
    public void issueStock(
            @PathVariable Long stockId,
            @RequestParam int quantity,
            @RequestParam String reference
    ) {
        realImportService.issueStock(stockId, quantity, reference);
    }

//    @GetMapping("{stockId}/ledger")
//    public List<StockLedgerRow> getLedger(@PathVariable Long stockId) {
//        return realImportService.getLedger(stockId);
//    }

//    @GetMapping("{stockId}/ledger")
//    public List<StockLedger> getLedger(@PathVariable Long stockId) {
//        return stockLedgerRepo
//                .findByStock_IdOrderByDateAsc(stockId);
//    }

//    @GetMapping("/stock/{stockId}/ledger")
//    public List<StockLedgerRow> getLedger(@PathVariable Long stockId) {
//        return realImportService.getLedger(stockId);
//    }

    @GetMapping("/stock-ledger")
    public List<StockLedgerRow> getAllStockLedger() {
        return realImportService.getAllLedger();
    }


}
