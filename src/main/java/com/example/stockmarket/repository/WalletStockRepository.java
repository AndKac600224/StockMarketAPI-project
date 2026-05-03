package com.example.stockmarket.repository;

import com.example.stockmarket.model.WalletStock;
import com.example.stockmarket.model.WalletStock.WalletStockId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WalletStockRepository extends JpaRepository<WalletStock, WalletStockId> {
    List<WalletStock> findById_WalletId(String walletId);
}
