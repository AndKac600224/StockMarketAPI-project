package com.example.stockmarket.dto;

import java.util.List;

public class BankStockResponse {

    private List<StockEntry> stocks;

    public BankStockResponse(List<StockEntry> stocks) {
        this.stocks = stocks;
    }

    public List<StockEntry> getStocks() {
        return stocks;
    }

    public void setStocks(List<StockEntry> stocks) {
        this.stocks = stocks;
    }
}
