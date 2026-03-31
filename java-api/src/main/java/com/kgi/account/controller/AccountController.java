package com.kgi.account.controller;

import com.kgi.account.model.BalanceResponse;
import com.kgi.account.model.ErrorResponse;
import com.kgi.account.model.Transaction;
import com.kgi.account.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 帳戶控制器 - REST API 端點
 * 
 * 對應 .NET Core 的 AccountController.cs
 * 使用 @RestController 註解（對應 .NET 的 [ApiController]）
 * 使用 @RequestMapping 定義基礎路徑（對應 .NET 的 [Route]）
 * 使用 @CrossOrigin 允許跨域請求（對應 .NET 的 UseCors）
 */
@RestController
@RequestMapping("/api/account")
@CrossOrigin(origins = "*")
public class AccountController {
    
    private final AccountService service;
    
    /**
     * 建構子注入
     * 對應 .NET Core 的建構子注入
     * Spring 4.3+ 單一建構子可省略 @Autowired
     */
    @Autowired
    public AccountController(AccountService service) {
        this.service = service;
    }
    
    /**
     * 查詢帳戶餘額
     * 對應 .NET Core 的 GetBalance 方法
     * 
     * 端點：GET /api/account/{accountId}/balance
     * 
     * @param accountId 帳戶編號（路徑參數）
     * @return 餘額資訊或錯誤訊息
     */
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<?> getBalance(@PathVariable String accountId) {
        // 檢查帳戶是否存在
        if (!service.accountExists(accountId)) {
            // 對應 .NET Core 的 NotFound(new { error, accountId })
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("帳戶不存在", accountId));
        }
        
        // 取得餘額
        BigDecimal balance = service.getBalance(accountId);
        
        // 對應 .NET Core 的 Ok(new { accountId, balance, currency = "TWD" })
        return ResponseEntity.ok(
            new BalanceResponse(accountId, balance, "TWD")
        );
    }
    
    /**
     * 查詢交易記錄
     * 對應 .NET Core 的 GetTransactions 方法
     * 
     * 端點：GET /api/account/{accountId}/transactions
     * 
     * @param accountId 帳戶編號（路徑參數）
     * @return 交易記錄列表或錯誤訊息
     */
    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<?> getTransactions(@PathVariable String accountId) {
        // 檢查帳戶是否存在
        if (!service.accountExists(accountId)) {
            // 對應 .NET Core 的 NotFound(new { error, accountId })
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("帳戶不存在", accountId));
        }
        
        // 取得交易記錄
        List<Transaction> transactions = service.getRecentTransactions(accountId);
        
        // 對應 .NET Core 的 Ok(transactions)
        return ResponseEntity.ok(transactions);
    }
}

// Made with Bob
