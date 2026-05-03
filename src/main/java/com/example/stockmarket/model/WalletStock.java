package com.example.stockmarket.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;

import java.io.Serializable;
import java.util.Objects;

@Entity
public class WalletStock {

    @Embeddable
    public static class WalletStockId implements Serializable {
        private String walletId;
        private String stockName;

        public WalletStockId() {
        }

        public WalletStockId(String walletId, String stockName) {
            this.stockName = stockName;
            this.walletId = walletId;
        }


        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof WalletStockId that)) return false;
            return Objects.equals(walletId, that.walletId) &&
                    Objects.equals(stockName, that.stockName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(walletId, stockName);
        }

        public String getStockName() {
            return stockName;
        }

        public void setStockName(String stockName) {
            this.stockName = stockName;
        }

        public String getWalletId() {
            return walletId;
        }

        public void setWalletId(String walletId) {
            this.walletId = walletId;
        }
    }

    @EmbeddedId
    private WalletStockId id;
    private long quantity;

    public WalletStock() {
    }

    public WalletStock(String walletId, String stockName, long quantity) {
        this.id = new WalletStockId(walletId, stockName);
        this.quantity = quantity;
    }

    public String getWalletId() {
        return id.getWalletId();
    }
    public String getStockName() {
        return id.getStockName();
    }

    public WalletStockId getId() {
        return id;
    }

    public void setId(WalletStockId id) {
        this.id = id;
    }

    public long getQuantity() {
        return quantity;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }
}








