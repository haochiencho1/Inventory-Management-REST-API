package com.example.inventory.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.inventory.service.AllowedItemCatalog;

@RestController
@RequestMapping("/api/allowed-items")
public class AllowedItemController {

    private final AllowedItemCatalog catalog;

    public AllowedItemController(AllowedItemCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<String> list() {
        return catalog.list();
    }
}
