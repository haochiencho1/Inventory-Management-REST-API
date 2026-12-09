package com.example.inventory.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.inventory.service.AllowedItemCatalog;

@WebMvcTest(AllowedItemController.class)
class AllowedItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AllowedItemCatalog catalog;

    @Test
    void listReturnsAllowedNames() throws Exception {
        when(catalog.list()).thenReturn(List.of("banana", "apple"));

        mockMvc.perform(get("/api/allowed-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("banana"))
                .andExpect(jsonPath("$[1]").value("apple"));
    }
}
