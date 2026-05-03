package com.example.stockmarket.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class BankStock {

    @Id
    private String stockName;
    private long quantity;

    public BankStock() {
    }

    public BankStock(String stockName, long quantity) {
        this.quantity = quantity;
        this.stockName = stockName;
    }


    public String getStockName() {
        return stockName;
    }

    public void setStockName(String stockName) {
        this.stockName = stockName;
    }

    public long getQuantity() {
        return quantity;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }
}

