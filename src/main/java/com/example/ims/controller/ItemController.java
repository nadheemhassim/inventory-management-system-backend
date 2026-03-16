package com.example.ims.controller;

import com.example.ims.entity.Item;
import com.example.ims.repository.ItemRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = "http://localhost:3000")
public class ItemController {

    private final ItemRepository itemRepository;

    public ItemController(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }


    @GetMapping
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    @PostMapping
    public Item createItem(@RequestBody Item item) {
        return itemRepository.save(item);
    }

    @PutMapping("/{id}")
    public Item updateItem(@PathVariable Long id, @RequestBody Item updatedItem) {

        Item existing = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        existing.setItemCode(updatedItem.getItemCode());
        existing.setDescription(updatedItem.getDescription());
        existing.setBarcode(updatedItem.getBarcode());   // 🔥 barcode update
        existing.setStockQty(updatedItem.getStockQty());

        return itemRepository.save(existing);
    }

}
