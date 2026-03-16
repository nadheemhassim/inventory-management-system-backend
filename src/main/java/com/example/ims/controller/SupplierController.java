package com.example.ims.controller;

import com.example.ims.entity.Supplier;
import com.example.ims.repository.SupplierRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@CrossOrigin(origins = "http://localhost:3000")

public class SupplierController {
    private final SupplierRepository repo;

    public SupplierController(SupplierRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public Supplier create(@RequestBody Supplier supplier) {
        return repo.save(supplier);
    }

    @GetMapping
    public List<Supplier> getAll() {
        return repo.findAll();
    }

}
