package com.example.inventory.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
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

import com.example.inventory.dto.WarehouseRequest;
import com.example.inventory.exception.ConflictException;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.model.Warehouse;
import com.example.inventory.service.WarehouseService;

@WebMvcTest(WarehouseController.class)
class WarehouseControllerTest {

    private static final String BODY = "{\"name\":\"Main\",\"location\":\"Oakland\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WarehouseService service;

    @Test
    void createReturns201WithLocation() throws Exception {
        when(service.create(any(WarehouseRequest.class))).thenReturn(new Warehouse(1L, "Main", "Oakland"));

        mockMvc.perform(post("/api/warehouses").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/warehouses/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Main"));
    }

    @Test
    void createWithBlankNameReturns400() throws Exception {
        mockMvc.perform(post("/api/warehouses").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"location\":\"Oakland\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("name")));
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mockMvc.perform(post("/api/warehouses").contentType(MediaType.APPLICATION_JSON).content("{nope"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listReturnsWarehouses() throws Exception {
        when(service.list()).thenReturn(List.of(new Warehouse(1L, "Main", "Oakland")));

        mockMvc.perform(get("/api/warehouses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].location").value("Oakland"));
    }

    @Test
    void getMissingReturns404() throws Exception {
        when(service.get(99L)).thenThrow(new NotFoundException("Warehouse 99 not found"));

        mockMvc.perform(get("/api/warehouses/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Warehouse 99 not found"));
    }

    @Test
    void updateReturnsUpdatedWarehouse() throws Exception {
        when(service.update(eq(1L), any(WarehouseRequest.class))).thenReturn(new Warehouse(1L, "Main", "Oakland"));

        mockMvc.perform(put("/api/warehouses/1").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/warehouses/1")).andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    void deleteWithItemsReturns409() throws Exception {
        doThrow(new ConflictException("still has items")).when(service).delete(1L);

        mockMvc.perform(delete("/api/warehouses/1")).andExpect(status().isConflict());
    }
}
