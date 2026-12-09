package com.example.inventory.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.inventory.dto.ItemQuantityRequest;
import com.example.inventory.dto.ItemRequest;
import com.example.inventory.dto.ItemResponse;
import com.example.inventory.exception.ConflictException;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.service.ItemService;

@WebMvcTest(ItemController.class)
class ItemControllerTest {

    private static final ItemResponse ITEM = new ItemResponse(1L, 1L, 2L, "Widget", "W-1", 5);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ItemService service;

    @Test
    void addReturns201WithLocation() throws Exception {
        when(service.add(eq(1L), any(ItemRequest.class))).thenReturn(ITEM);

        mockMvc.perform(post("/api/warehouses/1/items").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":2,\"quantity\":5}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/warehouses/1/items/2"))
                .andExpect(jsonPath("$.productName").value("Widget"))
                .andExpect(jsonPath("$.quantity").value(5));
    }

    @Test
    void addWithNegativeQuantityReturns400() throws Exception {
        mockMvc.perform(post("/api/warehouses/1/items").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":2,\"quantity\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addWithMissingProductIdReturns400() throws Exception {
        mockMvc.perform(post("/api/warehouses/1/items").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addDuplicateReturns409() throws Exception {
        when(service.add(eq(1L), any(ItemRequest.class))).thenThrow(new ConflictException("already there"));

        mockMvc.perform(post("/api/warehouses/1/items").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":2,\"quantity\":5}"))
                .andExpect(status().isConflict());
    }

    @Test
    void listReturnsItems() throws Exception {
        when(service.list(1L)).thenReturn(List.of(ITEM));

        mockMvc.perform(get("/api/warehouses/1/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("W-1"));
    }

    @Test
    void getMissingReturns404() throws Exception {
        when(service.get(1L, 2L)).thenThrow(new NotFoundException("not in warehouse"));

        mockMvc.perform(get("/api/warehouses/1/items/2")).andExpect(status().isNotFound());
    }

    @Test
    void updateQuantityReturnsItem() throws Exception {
        when(service.updateQuantity(eq(1L), eq(2L), any(ItemQuantityRequest.class))).thenReturn(ITEM);

        mockMvc.perform(put("/api/warehouses/1/items/2").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(5));
    }

    @Test
    void removeReturns204() throws Exception {
        mockMvc.perform(delete("/api/warehouses/1/items/2")).andExpect(status().isNoContent());

        verify(service).remove(1L, 2L);
    }
}
