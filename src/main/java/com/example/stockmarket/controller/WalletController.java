package com.example.stockmarket.controller;


import com.example.stockmarket.dto.StockEntry;
import com.example.stockmarket.dto.TradeRequest;
import com.example.stockmarket.dto.WalletResponse;
import com.example.stockmarket.model.WalletStock;
import com.example.stockmarket.service.WalletService;
import com.example.stockmarket.service.WalletService.TradeResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/wallets/{walletId}/stocks/{stockName}")
    public ResponseEntity<Void> trade(
            @PathVariable String walletId,
            @PathVariable String stockName,
            @RequestBody TradeRequest request)
    {
        TradeResult res = walletService.trade(walletId, stockName, request.getType());

        return switch (res) {
            case SUCCESS -> ResponseEntity.ok().build();
            case NOT_FOUND -> ResponseEntity.notFound().build();
            case BANK_EMPTY -> ResponseEntity.badRequest().build();
            case WALLET_EMPTY -> ResponseEntity.badRequest().build();
            case BAD_REQUEST -> ResponseEntity.badRequest().build();
        };
    }

    @GetMapping("/wallets/{walletId}")
    public ResponseEntity<WalletResponse> getWallet(@PathVariable String walletId) {
        List<WalletStock> oldStocks = walletService.getWalletStocks(walletId); //brzydkie

        List<StockEntry> entries = oldStocks.stream()
                .map(ws -> new StockEntry(ws.getStockName(), ws.getQuantity()))
                .toList(); //ladniej

        return ResponseEntity.ok(new WalletResponse(walletId, entries));
    }


    @GetMapping("/wallets/{walletId}/stocks/{stockName}")
    public ResponseEntity<Long> getWalletStock(
            @PathVariable String walletId,
            @PathVariable String stockName) {

        Optional<WalletStock> ws = walletService.getWalletStock(walletId, stockName);
        long quantity = ws.map(WalletStock::getQuantity).orElse(0L);

        return ResponseEntity.ok(quantity);
    }
}
