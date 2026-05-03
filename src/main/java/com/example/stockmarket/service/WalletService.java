package com.example.stockmarket.service;

import com.example.stockmarket.model.BankStock;
import com.example.stockmarket.model.WalletStock;
import com.example.stockmarket.model.WalletStock.WalletStockId;
import com.example.stockmarket.repository.WalletStockRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WalletService {

    private final WalletStockRepository walletStockRepository;
    private final BankService bankService;
    private final AuditLogService auditLogService;

    public WalletService(WalletStockRepository walletStockRepository, BankService bankService, AuditLogService auditLogService) {
        this.walletStockRepository = walletStockRepository;
        this.bankService = bankService;
        this.auditLogService = auditLogService;
    }

    public enum TradeResult {
        SUCCESS, NOT_FOUND, BANK_EMPTY, WALLET_EMPTY, BAD_REQUEST
    }

    public List<WalletStock> getWalletStocks(String walletId) {
        return walletStockRepository.findById_WalletId(walletId);
    }

    public Optional<WalletStock> getWalletStock(String walletId, String stockName) {
        return walletStockRepository.findById(new WalletStockId(stockName, walletId));
    }


    @Transactional
    public TradeResult trade(String walletId, String stockName, String type) {


        Optional<BankStock> bankStock = bankService.findStock(stockName);
        if (bankStock.isEmpty()) {
            return TradeResult.NOT_FOUND;
        }

        if ("buy".equals(type)) {
            if (bankStock.get().getQuantity() <= 0) {
                return TradeResult.BANK_EMPTY;
            }
            bankService.decreaseStock(stockName);
            addToWallet(walletId, stockName);
        } else if ("sell".equals(type)) {
            Optional<WalletStock> walletStock = getWalletStock(walletId, stockName);
            if (walletStock.isEmpty() || walletStock.get().getQuantity() <= 0) {
                return TradeResult.WALLET_EMPTY;
            }
            removeFromWallet(walletId, stockName);
            bankService.increaseStock(stockName);
        } else {
            return TradeResult.BAD_REQUEST;
        }

        auditLogService.log(type, walletId, stockName);
        return TradeResult.SUCCESS;
    }


    private void addToWallet(String walletId, String stockName) {
        WalletStockId id = new WalletStock.WalletStockId(walletId, stockName);
        WalletStock ws = walletStockRepository.findById(id).orElse(new WalletStock(stockName, walletId, 0));

        ws.setQuantity(ws.getQuantity() +1);
        walletStockRepository.save(ws);
    }


    private void removeFromWallet(String walletId, String stockName) {
        WalletStockId id = new WalletStockId(stockName, walletId);
        WalletStock ws = walletStockRepository.findById(id).orElseThrow();
        ws.setQuantity(ws.getQuantity() -1);
        walletStockRepository.save(ws);
    }
}






















