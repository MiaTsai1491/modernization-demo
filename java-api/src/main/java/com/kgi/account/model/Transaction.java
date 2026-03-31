package com.kgi.account.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易記錄資料模型
 * 
 * 對應 .NET Core 的 Transaction 類別
 * 使用 Lombok 簡化 Getter/Setter 程式碼
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {
    
    /**
     * 交易日期時間
     * 對應 .NET Core 的 DateTime
     */
    private LocalDateTime date;
    
    /**
     * 交易金額（正數為入帳，負數為支出）
     * 對應 .NET Core 的 decimal，使用 BigDecimal 確保精度
     */
    private BigDecimal amount;
    
    /**
     * 交易描述
     */
    private String description;
    
    /**
     * 交易後餘額
     * 使用 BigDecimal 確保金額精度
     */
    private BigDecimal balance;
}

// Made with Bob
