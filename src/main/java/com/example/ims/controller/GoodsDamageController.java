package com.example.ims.controller;


import com.example.ims.entity.GoodsDamage;
import com.example.ims.service.GoodsDamageService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/damage")
@CrossOrigin(origins = "http://localhost:3000")
public class GoodsDamageController {

    private final GoodsDamageService service;

    public GoodsDamageController(GoodsDamageService service) {
        this.service = service;
    }

    @PostMapping
    public void recordDamage(
            @RequestParam Long stockId,
            @RequestParam int quantity,
            @RequestParam String reason
    ) {
        service.recordDamage(stockId, quantity, reason);
    }

    // ======================================
    // 2️⃣ GET ALL DAMAGE RECORDS (GET)
    // ======================================
    @GetMapping
    public List<GoodsDamage> getAllDamage() {
        return service.getAllDamage();
    }
}
