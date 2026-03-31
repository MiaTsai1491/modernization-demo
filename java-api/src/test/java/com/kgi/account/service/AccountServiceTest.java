package com.kgi.account.service;

import com.kgi.account.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AccountService 單元測試
 * 
 * 使用 JUnit 5 測試框架
 * 測試業務邏輯層的所有方法
 */
@DisplayName("AccountService 單元測試")
class AccountServiceTest {
    
    private AccountService accountService;
    
    @BeforeEach
    void setUp() {
        // 在每個測試方法執行前初始化 AccountService
        accountService = new AccountService();
    }
    
    @Test
    @DisplayName("測試取得存在帳戶的餘額")
    void testGetBalance_ExistingAccount() {
        // Given: 已知的帳戶編號
        String accountId = "ACC001";
        BigDecimal expectedBalance = new BigDecimal("50000.00");
        
        // When: 呼叫 getBalance 方法
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then: 驗證回傳的餘額正確
        assertNotNull(actualBalance, "餘額不應為 null");
        assertEquals(0, expectedBalance.compareTo(actualBalance), 
            "ACC001 的餘額應為 50000.00");
    }
    
    @Test
    @DisplayName("測試取得不存在帳戶的餘額")
    void testGetBalance_NonExistingAccount() {
        // Given: 不存在的帳戶編號
        String accountId = "ACC999";
        
        // When: 呼叫 getBalance 方法
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then: 驗證回傳 0
        assertNotNull(actualBalance, "餘額不應為 null");
        assertEquals(0, BigDecimal.ZERO.compareTo(actualBalance), 
            "不存在的帳戶餘額應為 0");
    }
    
    @Test
    @DisplayName("測試所有測試帳戶的餘額")
    void testGetBalance_AllTestAccounts() {
        // Given & When & Then: 驗證所有測試帳戶
        assertEquals(0, new BigDecimal("50000.00").compareTo(
            accountService.getBalance("ACC001")), 
            "ACC001 餘額應為 50000.00");
        
        assertEquals(0, new BigDecimal("120000.00").compareTo(
            accountService.getBalance("ACC002")), 
            "ACC002 餘額應為 120000.00");
        
        assertEquals(0, new BigDecimal("8500.50").compareTo(
            accountService.getBalance("ACC003")), 
            "ACC003 餘額應為 8500.50");
    }
    
    @Test
    @DisplayName("測試帳戶存在性檢查 - 存在的帳戶")
    void testAccountExists_ExistingAccount() {
        // Given: 已知存在的帳戶編號
        String accountId = "ACC001";
        
        // When: 呼叫 accountExists 方法
        boolean exists = accountService.accountExists(accountId);
        
        // Then: 驗證帳戶存在
        assertTrue(exists, "ACC001 應該存在");
    }
    
    @Test
    @DisplayName("測試帳戶存在性檢查 - 不存在的帳戶")
    void testAccountExists_NonExistingAccount() {
        // Given: 不存在的帳戶編號
        String accountId = "ACC999";
        
        // When: 呼叫 accountExists 方法
        boolean exists = accountService.accountExists(accountId);
        
        // Then: 驗證帳戶不存在
        assertFalse(exists, "ACC999 不應該存在");
    }
    
    @Test
    @DisplayName("測試所有測試帳戶的存在性")
    void testAccountExists_AllTestAccounts() {
        // Given & When & Then: 驗證所有測試帳戶存在
        assertTrue(accountService.accountExists("ACC001"), "ACC001 應該存在");
        assertTrue(accountService.accountExists("ACC002"), "ACC002 應該存在");
        assertTrue(accountService.accountExists("ACC003"), "ACC003 應該存在");
        
        // 驗證不存在的帳戶
        assertFalse(accountService.accountExists("ACC999"), "ACC999 不應該存在");
        assertFalse(accountService.accountExists(""), "空字串帳號不應該存在");
    }
    
    @Test
    @DisplayName("測試取得交易記錄")
    void testGetRecentTransactions() {
        // Given: 已知的帳戶編號
        String accountId = "ACC001";
        
        // When: 呼叫 getRecentTransactions 方法
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Then: 驗證交易記錄
        assertNotNull(transactions, "交易記錄不應為 null");
        assertEquals(3, transactions.size(), "應該有 3 筆交易記錄");
        
        // 驗證第一筆交易（最新）
        Transaction firstTransaction = transactions.get(0);
        assertNotNull(firstTransaction.getDate(), "交易日期不應為 null");
        assertEquals(0, new BigDecimal("-500").compareTo(firstTransaction.getAmount()), 
            "第一筆交易金額應為 -500");
        assertEquals("ATM 提款", firstTransaction.getDescription(), 
            "第一筆交易描述應為 'ATM 提款'");
        assertNotNull(firstTransaction.getBalance(), "交易後餘額不應為 null");
        
        // 驗證第二筆交易
        Transaction secondTransaction = transactions.get(1);
        assertEquals(0, new BigDecimal("3000").compareTo(secondTransaction.getAmount()), 
            "第二筆交易金額應為 3000");
        assertEquals("薪資入帳", secondTransaction.getDescription(), 
            "第二筆交易描述應為 '薪資入帳'");
        
        // 驗證第三筆交易
        Transaction thirdTransaction = transactions.get(2);
        assertEquals(0, new BigDecimal("-1200").compareTo(thirdTransaction.getAmount()), 
            "第三筆交易金額應為 -1200");
        assertEquals("信用卡繳費", thirdTransaction.getDescription(), 
            "第三筆交易描述應為 '信用卡繳費'");
    }
    
    @Test
    @DisplayName("測試交易記錄的時間順序")
    void testGetRecentTransactions_TimeOrder() {
        // Given: 已知的帳戶編號
        String accountId = "ACC001";
        
        // When: 呼叫 getRecentTransactions 方法
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Then: 驗證交易記錄按時間倒序排列（最新在前）
        assertTrue(transactions.get(0).getDate().isAfter(transactions.get(1).getDate()),
            "第一筆交易應該比第二筆交易新");
        assertTrue(transactions.get(1).getDate().isAfter(transactions.get(2).getDate()),
            "第二筆交易應該比第三筆交易新");
    }
    
    @Test
    @DisplayName("測試不同帳戶的交易記錄")
    void testGetRecentTransactions_DifferentAccounts() {
        // Given: 不同的帳戶編號
        String account1 = "ACC001";
        String account2 = "ACC002";
        
        // When: 取得不同帳戶的交易記錄
        List<Transaction> transactions1 = accountService.getRecentTransactions(account1);
        List<Transaction> transactions2 = accountService.getRecentTransactions(account2);
        
        // Then: 驗證都有交易記錄
        assertNotNull(transactions1, "ACC001 的交易記錄不應為 null");
        assertNotNull(transactions2, "ACC002 的交易記錄不應為 null");
        assertEquals(3, transactions1.size(), "ACC001 應該有 3 筆交易記錄");
        assertEquals(3, transactions2.size(), "ACC002 應該有 3 筆交易記錄");
    }
    
    @Test
    @DisplayName("測試 null 帳號的處理")
    void testNullAccountId() {
        // Given: null 帳號
        String accountId = null;
        
        // When & Then: 驗證方法不會拋出異常
        assertDoesNotThrow(() -> {
            BigDecimal balance = accountService.getBalance(accountId);
            assertEquals(0, BigDecimal.ZERO.compareTo(balance), 
                "null 帳號的餘額應為 0");
        }, "處理 null 帳號時不應拋出異常");
        
        assertDoesNotThrow(() -> {
            boolean exists = accountService.accountExists(accountId);
            assertFalse(exists, "null 帳號不應該存在");
        }, "檢查 null 帳號存在性時不應拋出異常");
    }
    
    @Test
    @DisplayName("測試空字串帳號的處理")
    void testEmptyAccountId() {
        // Given: 空字串帳號
        String accountId = "";
        
        // When & Then: 驗證方法不會拋出異常
        assertDoesNotThrow(() -> {
            BigDecimal balance = accountService.getBalance(accountId);
            assertEquals(0, BigDecimal.ZERO.compareTo(balance), 
                "空字串帳號的餘額應為 0");
        }, "處理空字串帳號時不應拋出異常");
        
        assertDoesNotThrow(() -> {
            boolean exists = accountService.accountExists(accountId);
            assertFalse(exists, "空字串帳號不應該存在");
        }, "檢查空字串帳號存在性時不應拋出異常");
    }
}

// Made with Bob
