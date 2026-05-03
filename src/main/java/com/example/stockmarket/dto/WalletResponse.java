package com.example.stockmarket.dto;

import java.util.List;

public class WalletResponse {

    private String id;
    private List<StockEntry> stocks;

    public WalletResponse(String id, List<StockEntry> stocks) {
        this.id = id;
        this.stocks = stocks;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<StockEntry> getStocks() {
        return stocks;
    }

    public void setStocks(List<StockEntry> stocks) {
        this.stocks = stocks;
    }
}


