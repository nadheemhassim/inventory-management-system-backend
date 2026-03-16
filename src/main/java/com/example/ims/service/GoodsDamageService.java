package com.example.ims.service;

import com.example.ims.entity.GoodsDamage;
import com.example.ims.entity.Stock;
import com.example.ims.entity.StockLedger;
import com.example.ims.enums.StockMovementType;
import com.example.ims.repository.GoodsDamageRepository;
import com.example.ims.repository.StockLedgerRepository;
import com.example.ims.repository.StockRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class GoodsDamageService {
    private final StockRepository stockRepo;
    private final StockLedgerRepository ledgerRepo;
    private final GoodsDamageRepository damageRepo;

    public GoodsDamageService(
            StockRepository stockRepo,
            StockLedgerRepository ledgerRepo,
            GoodsDamageRepository damageRepo
    ) {
        this.stockRepo = stockRepo;
        this.ledgerRepo = ledgerRepo;
        this.damageRepo = damageRepo;
    }

    public void recordDamage(Long stockId, int qty, String reason) {

        Stock stock = stockRepo.findById(stockId)
                .orElseThrow(() -> new RuntimeException("Stock not found"));

        if (qty <= 0)
            throw new RuntimeException("Invalid quantity");

        if (qty > stock.getQuantity())
            throw new RuntimeException("Not enough stock");

        BigDecimal unitCost = stock.getUnitCost();
        BigDecimal totalLoss =
                unitCost.multiply(BigDecimal.valueOf(qty));

        // 🔻 Reduce stock
        stock.setQuantity(stock.getQuantity() - qty);
        stock.setTotalCost(
                unitCost.multiply(BigDecimal.valueOf(stock.getQuantity()))
        );
        stockRepo.save(stock);

        // 🧾 Ledger entry
        StockLedger ledger = new StockLedger();
        ledger.setStock(stock);
        ledger.setDate(LocalDate.now());
        ledger.setType(StockMovementType.DAMAGE);
        ledger.setQuantity(qty);
        ledger.setUnitCost(unitCost);
        ledger.setTotalCost(totalLoss);
        ledger.setReference("DAMAGED");

        ledgerRepo.save(ledger);

        // 📄 Damage record
        GoodsDamage damage = new GoodsDamage();
        damage.setStock(stock);
        damage.setQuantity(qty);
        damage.setReason(reason);
        damage.setUnitCost(unitCost);
        damage.setTotalLoss(totalLoss);
        damage.setDamageDate(LocalDate.now());

        damageRepo.save(damage);
    }

    public List<GoodsDamage> getAllDamage() {
        return damageRepo.findAll();
    }
}
