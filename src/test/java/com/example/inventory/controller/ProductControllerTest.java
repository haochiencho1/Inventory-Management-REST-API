package com.example.inventory.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.inventory.dto.ProductRequest;
import com.example.inventory.exception.ConflictException;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.model.Product;
import com.example.inventory.service.ProductService;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    private static final String BODY = "{\"name\":\"Widget\",\"sku\":\"W-1\",\"price\":9.99}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService service;

    @Test
    void createReturns201WithLocation() throws Exception {
        when(service.create(any(ProductRequest.class)))
                .thenReturn(new Product(1L, "Widget", "W-1", new BigDecimal("9.99")));

        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/products/1"))
                .andExpect(jsonPath("$.sku").value("W-1"))
                .andExpect(jsonPath("$.price").value(9.99));
    }

    @Test
    void createWithInvalidFieldsReturns400() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"sku\":\"W-1\",\"price\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createWithMissingPriceReturns400() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Widget\",\"sku\":\"W-1\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateSkuReturns409() throws Exception {
        when(service.create(any(ProductRequest.class))).thenThrow(new ConflictException("SKU taken"));

        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("SKU taken"));
    }

    @Test
    void listReturnsProducts() throws Exception {
        when(service.list()).thenReturn(List.of(new Product(1L, "Widget", "W-1", new BigDecimal("9.99"))));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Widget"));
    }

    @Test
    void getMissingReturns404() throws Exception {
        when(service.get(99L)).thenThrow(new NotFoundException("Product 99 not found"));

        mockMvc.perform(get("/api/products/99")).andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/products/1")).andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}
