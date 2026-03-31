package com.kgi.account.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 餘額查詢回應模型
 * 
 * 對應 .NET Core 的匿名物件回應：
 * new { accountId, balance, currency = "TWD" }
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BalanceResponse {
    
    /**
     * 帳戶編號
     */
    private String accountId;
    
    /**
     * 帳戶餘額
     * 使用 BigDecimal 確保金額精度
     */
    private BigDecimal balance;
    
    /**
     * 幣別（預設為 TWD）
     */
    private String currency;
}

// Made with Bob
