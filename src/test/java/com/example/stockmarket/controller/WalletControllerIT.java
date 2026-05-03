package com.example.stockmarket.controller;

import com.example.stockmarket.model.BankStock;
import com.example.stockmarket.repository.BankStockRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WalletControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BankStockRepository bankStockRepository;

    @BeforeEach
    void setupDataBase() {
        bankStockRepository.save(new BankStock("Google", 100));
    }

    void shoutReturn404WhenStockDoesNotExist() throws Exception{
        mockMvc.perform(post("/wallets/Kacper/stocks/UfoStock").contentType(MediaType.APPLICATION_JSON).content("{\"type\": \"buy\"}"))
                .andExpect(status().isNotFound());
    }

    void shouldReturn200WhenBuyingAvailableStock() throws Exception {
        mockMvc.perform(post("/wallets/Kacper/stocks/Google").contentType(MediaType.APPLICATION_JSON).content("{\"type\": \"buy\"}"))
                .andExpect(status().isOk());
    }
}
