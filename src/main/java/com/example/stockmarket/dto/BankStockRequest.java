package com.example.stockmarket.dto;

import java.util.List;

public class BankStockRequest {

    private List<StockEntry> stocks;

    public List<StockEntry> getStocks() {
        return stocks;
    }

    public void setStocks(List<StockEntry> stocks) {
        this.stocks = stocks;
    }
}

