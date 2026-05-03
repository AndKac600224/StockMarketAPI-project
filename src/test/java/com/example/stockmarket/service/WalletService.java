package com.example.stockmarket.service;

import com.example.stockmarket.model.BankStock;
import com.example.stockmarket.model.WalletStock.WalletStockId;
import com.example.stockmarket.repository.WalletStockRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock private BankService bankService;
    @Mock private WalletStockRepository walletStockRepository;
    @Mock private AuditLogService auditLogService;

    @InjectMocks private WalletService walletService;

    @Test
    void shouldReturnWalletEmptyWhenSellingWithoutStock() {

        String walletId = "Kacper";
        String stockName = "Apple";

        when(bankService.findStock(stockName)).thenReturn(Optional.of(new BankStock(stockName, 100)));

        lenient().when(walletStockRepository.findById(new WalletStockId(walletId, stockName))).thenReturn(Optional.empty());

        WalletService.TradeResult result = walletService.trade(walletId, stockName, "sell");

        assertEquals(WalletService.TradeResult.WALLET_EMPTY, result);

        verify(auditLogService, never()).log(anyString(), anyString(), anyString());

    }
}
