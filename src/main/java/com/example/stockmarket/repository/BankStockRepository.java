package com.example.stockmarket.repository;

import com.example.stockmarket.model.BankStock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankStockRepository extends JpaRepository<BankStock, String>  {
}
