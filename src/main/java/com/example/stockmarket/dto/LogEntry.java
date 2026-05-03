
package com.example.stockmarket.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LogEntry {
    private String type;

    @JsonProperty("wallet_id")
    private String walletId;

    @JsonProperty("stock_name")
    private String stockName;

    public LogEntry(String type, String walletId, String stockName) {
        this.type = type;
        this.walletId = walletId;
        this.stockName = stockName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getWalletId() {
        return walletId;
    }

    public void setWalletId(String walletId) {
        this.walletId = walletId;
    }

    public String getStockName() {
        return stockName;
    }

    public void setStockName(String stockName) {
        this.stockName = stockName;
    }
}
