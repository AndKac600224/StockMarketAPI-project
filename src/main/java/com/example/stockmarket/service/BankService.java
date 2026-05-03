package com.example.stockmarket.service;

import com.example.stockmarket.model.BankStock;
import com.example.stockmarket.repository.BankStockRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BankService {

    private final BankStockRepository bankStockRepository;

    public BankService(BankStockRepository bankStockRepository) {
        this.bankStockRepository = bankStockRepository;
    }

    public List<BankStock> getAllStocks() {
        return bankStockRepository.findAll();
    }

    @Transactional
    public void setStocks(List<BankStock> stocks) {
        bankStockRepository.deleteAll();
        bankStockRepository.saveAll(stocks);
    }

    public Optional<BankStock> findStock(String stockName) {
        return bankStockRepository.findById(stockName);
    }

    @Transactional
    public void decreaseStock(String stockName) {
        BankStock stock = bankStockRepository.findById(stockName).orElseThrow(() -> new RuntimeException("Stock not found"));
        stock.setQuantity(stock.getQuantity() - 1);
        bankStockRepository.save(stock);
    }

    @Transactional
    public void increaseStock(String stockName) {
        BankStock stock = bankStockRepository.findById(stockName).orElse(new BankStock(stockName, 0));
        stock.setQuantity(stock.getQuantity() +1);
        bankStockRepository.save(stock);
    }

}
