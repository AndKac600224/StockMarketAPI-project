package com.example.stockmarket.controller;

import com.example.stockmarket.dto.BankStockRequest;
import com.example.stockmarket.dto.BankStockResponse;
import com.example.stockmarket.dto.StockEntry;
import com.example.stockmarket.model.BankStock;
import com.example.stockmarket.service.BankService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class StockController {
    private final BankService bankService;

    public StockController(BankService bankService) {
        this.bankService = bankService;
    }

    @GetMapping("/stocks")
    public ResponseEntity<BankStockResponse> getStocks() {
        List<BankStock> oldStocks = bankService.getAllStocks();

        List<StockEntry> entries = oldStocks.stream()
                .map(stock -> new StockEntry(stock.getStockName(), stock.getQuantity()))
                .toList();

        return ResponseEntity.ok(new BankStockResponse(entries));
    }

    @PostMapping("/stocks")
    public ResponseEntity<Void> setStocks(@RequestBody BankStockRequest request) {

        List<BankStock> newStocks = request.getStocks().stream()
                .map(entry -> new BankStock(entry.getName(), entry.getQuantity()))
                .toList();

        bankService.setStocks(newStocks);

        return ResponseEntity.ok().build();
    }
}
