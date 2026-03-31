package com.kgi.account.service;

import com.kgi.account.model.Transaction;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 帳戶服務 - 業務邏輯層
 * 
 * 對應 .NET Core 的 AccountService.cs
 * 使用 @Service 註解讓 Spring 管理此服務（對應 .NET 的 AddSingleton）
 */
@Service
public class AccountService {
    
    /**
     * 模擬銀行的帳戶資料
     * 對應 .NET Core 的 Dictionary<string, decimal>
     * 使用 static final 確保資料在應用程式生命週期內保持一致
     */
    private static final Map<String, BigDecimal> accounts = new HashMap<>();
    
    // 靜態初始化區塊（對應 .NET 的 new() 初始化語法）
    static {
        accounts.put("ACC001", new BigDecimal("50000.00"));   // 張先生的帳戶
        accounts.put("ACC002", new BigDecimal("120000.00"));  // 李小姐的帳戶
        accounts.put("ACC003", new BigDecimal("8500.50"));    // 王先生的帳戶
    }
    
    /**
     * 取得帳戶餘額
     * 對應 .NET Core 的 GetBalance 方法
     * 
     * @param accountId 帳戶編號
     * @return 帳戶餘額，若帳戶不存在則回傳 0
     */
    public BigDecimal getBalance(String accountId) {
        return accounts.getOrDefault(accountId, BigDecimal.ZERO);
    }
    
    /**
     * 檢查帳戶是否存在
     * 對應 .NET Core 的 AccountExists 方法
     * 
     * @param accountId 帳戶編號
     * @return 帳戶是否存在
     */
    public boolean accountExists(String accountId) {
        return accounts.containsKey(accountId);
    }
    
    /**
     * 取得近期交易記錄
     * 對應 .NET Core 的 GetRecentTransactions 方法
     * 
     * @param accountId 帳戶編號
     * @return 交易記錄列表（從最新到最舊）
     */
    public List<Transaction> getRecentTransactions(String accountId) {
        BigDecimal currentBalance = getBalance(accountId);
        
        // 回傳模擬的交易記錄（從最新到最舊）
        // 對應 .NET Core 的 new List<Transaction> { ... }
        return Arrays.asList(
            new Transaction(
                LocalDateTime.now().minusDays(1),           // 昨天
                new BigDecimal("-500"),                      // 支出 500
                "ATM 提款",
                currentBalance                               // 交易後餘額：50000
            ),
            new Transaction(
                LocalDateTime.now().minusDays(2),           // 前天
                new BigDecimal("3000"),                      // 入帳 3000
                "薪資入帳",
                currentBalance.add(new BigDecimal("500"))   // 交易後餘額：50500
            ),
            new Transaction(
                LocalDateTime.now().minusDays(5),           // 5天前
                new BigDecimal("-1200"),                     // 支出 1200
                "信用卡繳費",
                currentBalance.add(new BigDecimal("500"))   // 交易後餘額：47500
                              .subtract(new BigDecimal("3000"))
            )
        );
    }
}

// Made with Bob
