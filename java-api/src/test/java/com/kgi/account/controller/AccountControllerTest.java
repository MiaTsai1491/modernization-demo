package com.kgi.account.controller;

import com.kgi.account.model.BalanceResponse;
import com.kgi.account.model.ErrorResponse;
import com.kgi.account.model.Transaction;
import com.kgi.account.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * AccountController 單元測試
 * 
 * 使用 JUnit 5 + Mockito 測試框架
 * 使用 @Mock 模擬 AccountService 依賴
 * 使用 @InjectMocks 自動注入 Mock 物件到 Controller
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AccountController 單元測試")
class AccountControllerTest {
    
    @Mock
    private AccountService accountService;
    
    @InjectMocks
    private AccountController accountController;
    
    @BeforeEach
    void setUp() {
        // MockitoExtension 會自動初始化 @Mock 和 @InjectMocks
        // 這裡可以設定共用的 Mock 行為（如果需要）
    }
    
    // ==================== 測試 getBalance 方法 ====================
    
    @Test
    @DisplayName("測試查詢餘額 - 成功情境")
    void testGetBalance_Success() {
        // Given: 模擬帳戶存在且有餘額
        String accountId = "ACC001";
        BigDecimal expectedBalance = new BigDecimal("50000.00");
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getBalance(accountId)).thenReturn(expectedBalance);
        
        // When: 呼叫 getBalance 方法
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then: 驗證回應
        assertNotNull(response, "回應不應為 null");
        assertEquals(HttpStatus.OK, response.getStatusCode(), "狀態碼應為 200 OK");
        
        // 驗證回應內容
        assertTrue(response.getBody() instanceof BalanceResponse, 
            "回應內容應為 BalanceResponse");
        BalanceResponse balanceResponse = (BalanceResponse) response.getBody();
        assertNotNull(balanceResponse, "BalanceResponse 不應為 null");
        assertEquals(accountId, balanceResponse.getAccountId(), 
            "帳號應為 " + accountId);
        assertEquals(0, expectedBalance.compareTo(balanceResponse.getBalance()), 
            "餘額應為 50000.00");
        assertEquals("TWD", balanceResponse.getCurrency(), 
            "幣別應為 TWD");
        
        // 驗證 Mock 方法被呼叫
        verify(accountService, times(1)).accountExists(accountId);
        verify(accountService, times(1)).getBalance(accountId);
    }
    
    @Test
    @DisplayName("測試查詢餘額 - 帳戶不存在")
    void testGetBalance_AccountNotFound() {
        // Given: 模擬帳戶不存在
        String accountId = "ACC999";
        
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When: 呼叫 getBalance 方法
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then: 驗證回應
        assertNotNull(response, "回應不應為 null");
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(), 
            "狀態碼應為 404 NOT_FOUND");
        
        // 驗證回應內容
        assertTrue(response.getBody() instanceof ErrorResponse, 
            "回應內容應為 ErrorResponse");
        ErrorResponse errorResponse = (ErrorResponse) response.getBody();
        assertNotNull(errorResponse, "ErrorResponse 不應為 null");
        assertEquals("帳戶不存在", errorResponse.getError(), 
            "錯誤訊息應為 '帳戶不存在'");
        assertEquals(accountId, errorResponse.getAccountId(), 
            "帳號應為 " + accountId);
        
        // 驗證 Mock 方法被呼叫
        verify(accountService, times(1)).accountExists(accountId);
        verify(accountService, never()).getBalance(accountId); // 不應呼叫 getBalance
    }
    
    @Test
    @DisplayName("測試查詢餘額 - 多個測試帳戶")
    void testGetBalance_MultipleAccounts() {
        // Given: 模擬多個帳戶
        String[] accountIds = {"ACC001", "ACC002", "ACC003"};
        BigDecimal[] balances = {
            new BigDecimal("50000.00"),
            new BigDecimal("120000.00"),
            new BigDecimal("8500.50")
        };
        
        for (int i = 0; i < accountIds.length; i++) {
            when(accountService.accountExists(accountIds[i])).thenReturn(true);
            when(accountService.getBalance(accountIds[i])).thenReturn(balances[i]);
        }
        
        // When & Then: 驗證每個帳戶
        for (int i = 0; i < accountIds.length; i++) {
            ResponseEntity<?> response = accountController.getBalance(accountIds[i]);
            
            assertEquals(HttpStatus.OK, response.getStatusCode());
            BalanceResponse balanceResponse = (BalanceResponse) response.getBody();
            assertNotNull(balanceResponse);
            assertEquals(accountIds[i], balanceResponse.getAccountId());
            assertEquals(0, balances[i].compareTo(balanceResponse.getBalance()));
            assertEquals("TWD", balanceResponse.getCurrency());
        }
    }
    
    @Test
    @DisplayName("測試查詢餘額 - 餘額為零的帳戶")
    void testGetBalance_ZeroBalance() {
        // Given: 模擬餘額為零的帳戶
        String accountId = "ACC000";
        BigDecimal zeroBalance = BigDecimal.ZERO;
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getBalance(accountId)).thenReturn(zeroBalance);
        
        // When: 呼叫 getBalance 方法
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then: 驗證回應
        assertEquals(HttpStatus.OK, response.getStatusCode());
        BalanceResponse balanceResponse = (BalanceResponse) response.getBody();
        assertNotNull(balanceResponse);
        assertEquals(0, BigDecimal.ZERO.compareTo(balanceResponse.getBalance()));
    }
    
    // ==================== 測試 getTransactions 方法 ====================
    
    @Test
    @DisplayName("測試查詢交易記錄 - 成功情境")
    void testGetTransactions_Success() {
        // Given: 模擬帳戶存在且有交易記錄
        String accountId = "ACC001";
        List<Transaction> expectedTransactions = Arrays.asList(
            new Transaction(
                LocalDateTime.now().minusDays(1),
                new BigDecimal("-500"),
                "ATM 提款",
                new BigDecimal("50000.00")
            ),
            new Transaction(
                LocalDateTime.now().minusDays(2),
                new BigDecimal("3000"),
                "薪資入帳",
                new BigDecimal("50500.00")
            ),
            new Transaction(
                LocalDateTime.now().minusDays(5),
                new BigDecimal("-1200"),
                "信用卡繳費",
                new BigDecimal("47500.00")
            )
        );
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(expectedTransactions);
        
        // When: 呼叫 getTransactions 方法
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then: 驗證回應
        assertNotNull(response, "回應不應為 null");
        assertEquals(HttpStatus.OK, response.getStatusCode(), "狀態碼應為 200 OK");
        
        // 驗證回應內容
        assertTrue(response.getBody() instanceof List, "回應內容應為 List");
        @SuppressWarnings("unchecked")
        List<Transaction> transactions = (List<Transaction>) response.getBody();
        assertNotNull(transactions, "交易記錄不應為 null");
        assertEquals(3, transactions.size(), "應該有 3 筆交易記錄");
        
        // 驗證第一筆交易
        Transaction firstTransaction = transactions.get(0);
        assertEquals(0, new BigDecimal("-500").compareTo(firstTransaction.getAmount()));
        assertEquals("ATM 提款", firstTransaction.getDescription());
        
        // 驗證 Mock 方法被呼叫
        verify(accountService, times(1)).accountExists(accountId);
        verify(accountService, times(1)).getRecentTransactions(accountId);
    }
    
    @Test
    @DisplayName("測試查詢交易記錄 - 帳戶不存在")
    void testGetTransactions_AccountNotFound() {
        // Given: 模擬帳戶不存在
        String accountId = "ACC999";
        
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When: 呼叫 getTransactions 方法
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then: 驗證回應
        assertNotNull(response, "回應不應為 null");
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(), 
            "狀態碼應為 404 NOT_FOUND");
        
        // 驗證回應內容
        assertTrue(response.getBody() instanceof ErrorResponse, 
            "回應內容應為 ErrorResponse");
        ErrorResponse errorResponse = (ErrorResponse) response.getBody();
        assertNotNull(errorResponse, "ErrorResponse 不應為 null");
        assertEquals("帳戶不存在", errorResponse.getError(), 
            "錯誤訊息應為 '帳戶不存在'");
        assertEquals(accountId, errorResponse.getAccountId(), 
            "帳號應為 " + accountId);
        
        // 驗證 Mock 方法被呼叫
        verify(accountService, times(1)).accountExists(accountId);
        verify(accountService, never()).getRecentTransactions(accountId); // 不應呼叫 getRecentTransactions
    }
    
    @Test
    @DisplayName("測試查詢交易記錄 - 空交易記錄")
    void testGetTransactions_EmptyList() {
        // Given: 模擬帳戶存在但沒有交易記錄
        String accountId = "ACC000";
        List<Transaction> emptyTransactions = Arrays.asList();
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(emptyTransactions);
        
        // When: 呼叫 getTransactions 方法
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then: 驗證回應
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        List<Transaction> transactions = (List<Transaction>) response.getBody();
        assertNotNull(transactions);
        assertEquals(0, transactions.size(), "交易記錄應為空");
    }
    
    @Test
    @DisplayName("測試查詢交易記錄 - 驗證交易記錄內容")
    void testGetTransactions_VerifyContent() {
        // Given: 模擬特定的交易記錄
        String accountId = "ACC001";
        LocalDateTime transactionDate = LocalDateTime.of(2026, 3, 30, 10, 30);
        Transaction expectedTransaction = new Transaction(
            transactionDate,
            new BigDecimal("-500.00"),
            "ATM 提款",
            new BigDecimal("49500.00")
        );
        List<Transaction> transactions = Arrays.asList(expectedTransaction);
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(transactions);
        
        // When: 呼叫 getTransactions 方法
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then: 驗證交易記錄詳細內容
        @SuppressWarnings("unchecked")
        List<Transaction> actualTransactions = (List<Transaction>) response.getBody();
        assertNotNull(actualTransactions);
        assertEquals(1, actualTransactions.size());
        
        Transaction actualTransaction = actualTransactions.get(0);
        assertEquals(transactionDate, actualTransaction.getDate());
        assertEquals(0, new BigDecimal("-500.00").compareTo(actualTransaction.getAmount()));
        assertEquals("ATM 提款", actualTransaction.getDescription());
        assertEquals(0, new BigDecimal("49500.00").compareTo(actualTransaction.getBalance()));
    }
    
    // ==================== 測試邊界情況 ====================
    
    @Test
    @DisplayName("測試 null 帳號 - getBalance")
    void testGetBalance_NullAccountId() {
        // Given: null 帳號
        String accountId = null;
        
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When: 呼叫 getBalance 方法
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then: 驗證回應為 404
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
    
    @Test
    @DisplayName("測試空字串帳號 - getBalance")
    void testGetBalance_EmptyAccountId() {
        // Given: 空字串帳號
        String accountId = "";
        
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When: 呼叫 getBalance 方法
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then: 驗證回應為 404
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
    
    @Test
    @DisplayName("測試 null 帳號 - getTransactions")
    void testGetTransactions_NullAccountId() {
        // Given: null 帳號
        String accountId = null;
        
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When: 呼叫 getTransactions 方法
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then: 驗證回應為 404
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
    
    @Test
    @DisplayName("測試空字串帳號 - getTransactions")
    void testGetTransactions_EmptyAccountId() {
        // Given: 空字串帳號
        String accountId = "";
        
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When: 呼叫 getTransactions 方法
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then: 驗證回應為 404
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
    
    // ==================== 測試 Mock 互動 ====================
    
    @Test
    @DisplayName("驗證 Service 方法呼叫次數")
    void testServiceMethodInvocations() {
        // Given
        String accountId = "ACC001";
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getBalance(accountId)).thenReturn(new BigDecimal("50000.00"));
        
        // When: 多次呼叫 getBalance
        accountController.getBalance(accountId);
        accountController.getBalance(accountId);
        accountController.getBalance(accountId);
        
        // Then: 驗證 accountExists 被呼叫 3 次
        verify(accountService, times(3)).accountExists(accountId);
        verify(accountService, times(3)).getBalance(accountId);
    }
    
    @Test
    @DisplayName("驗證錯誤情境不會呼叫 getBalance")
    void testErrorScenarioDoesNotCallGetBalance() {
        // Given: 帳戶不存在
        String accountId = "ACC999";
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When: 呼叫 getBalance
        accountController.getBalance(accountId);
        
        // Then: 驗證 getBalance 從未被呼叫
        verify(accountService, never()).getBalance(anyString());
    }
    
    @Test
    @DisplayName("驗證錯誤情境不會呼叫 getRecentTransactions")
    void testErrorScenarioDoesNotCallGetRecentTransactions() {
        // Given: 帳戶不存在
        String accountId = "ACC999";
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When: 呼叫 getTransactions
        accountController.getTransactions(accountId);
        
        // Then: 驗證 getRecentTransactions 從未被呼叫
        verify(accountService, never()).getRecentTransactions(anyString());
    }
}

// Made with Bob
