package com.example.inventory.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** The fixed list of item names that products are allowed to use. */
@Component
public class AllowedItemCatalog {

    private final List<String> names;

    public AllowedItemCatalog(@Value("${inventory.allowed-items}") List<String> names) {
        this.names = names.stream().map(String::trim).filter(n -> !n.isEmpty()).toList();
    }

    public List<String> list() {
        return names;
    }

    public boolean isAllowed(String name) {
        return name != null && names.stream().anyMatch(n -> n.equalsIgnoreCase(name.trim()));
    }
}
