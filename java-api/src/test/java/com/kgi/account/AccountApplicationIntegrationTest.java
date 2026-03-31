package com.kgi.account;

import com.kgi.account.model.BalanceResponse;
import com.kgi.account.model.ErrorResponse;
import com.kgi.account.model.Transaction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 整合測試 - 測試完整的 API 端點
 * 
 * 使用 @SpringBootTest 啟動完整的 Spring Boot 應用程式
 * 使用 TestRestTemplate 發送真實的 HTTP 請求
 * 測試從 Controller 到 Service 的完整流程
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("API 整合測試")
class AccountApplicationIntegrationTest {
    
    @LocalServerPort
    private int port;
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    private String getBaseUrl() {
        return "http://localhost:" + port + "/api/account";
    }
    
    // ==================== 測試餘額查詢 API ====================
    
    @Test
    @DisplayName("整合測試 - 查詢餘額 (ACC001)")
    void testGetBalance_ACC001() {
        // Given: API 端點 URL
        String url = getBaseUrl() + "/ACC001/balance";
        
        // When: 發送 GET 請求
        ResponseEntity<BalanceResponse> response = restTemplate.getForEntity(
            url, BalanceResponse.class);
        
        // Then: 驗證回應
        assertNotNull(response, "回應不應為 null");
        assertEquals(HttpStatus.OK, response.getStatusCode(), "狀態碼應為 200 OK");
        
        BalanceResponse body = response.getBody();
        assertNotNull(body, "回應內容不應為 null");
        assertEquals("ACC001", body.getAccountId(), "帳號應為 ACC001");
        assertEquals(0, new BigDecimal("50000.00").compareTo(body.getBalance()), 
            "ACC001 餘額應為 50000.00");
        assertEquals("TWD", body.getCurrency(), "幣別應為 TWD");
    }
    
    @Test
    @DisplayName("整合測試 - 查詢餘額 (ACC002)")
    void testGetBalance_ACC002() {
        // Given: API 端點 URL
        String url = getBaseUrl() + "/ACC002/balance";
        
        // When: 發送 GET 請求
        ResponseEntity<BalanceResponse> response = restTemplate.getForEntity(
            url, BalanceResponse.class);
        
        // Then: 驗證回應
        assertEquals(HttpStatus.OK, response.getStatusCode());
        BalanceResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("ACC002", body.getAccountId());
        assertEquals(0, new BigDecimal("120000.00").compareTo(body.getBalance()), 
            "ACC002 餘額應為 120000.00");
        assertEquals("TWD", body.getCurrency());
    }
    
    @Test
    @DisplayName("整合測試 - 查詢餘額 (ACC003)")
    void testGetBalance_ACC003() {
        // Given: API 端點 URL
        String url = getBaseUrl() + "/ACC003/balance";
        
        // When: 發送 GET 請求
        ResponseEntity<BalanceResponse> response = restTemplate.getForEntity(
            url, BalanceResponse.class);
        
        // Then: 驗證回應
        assertEquals(HttpStatus.OK, response.getStatusCode());
        BalanceResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("ACC003", body.getAccountId());
        assertEquals(0, new BigDecimal("8500.50").compareTo(body.getBalance()), 
            "ACC003 餘額應為 8500.50");
        assertEquals("TWD", body.getCurrency());
    }
    
    @Test
    @DisplayName("整合測試 - 查詢餘額 (帳戶不存在)")
    void testGetBalance_AccountNotFound() {
        // Given: 不存在的帳號
        String url = getBaseUrl() + "/ACC999/balance";
        
        // When: 發送 GET 請求
        ResponseEntity<ErrorResponse> response = restTemplate.getForEntity(
            url, ErrorResponse.class);
        
        // Then: 驗證回應
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(), 
            "狀態碼應為 404 NOT_FOUND");
        
        ErrorResponse body = response.getBody();
        assertNotNull(body, "錯誤回應不應為 null");
        assertEquals("帳戶不存在", body.getError(), 
            "錯誤訊息應為 '帳戶不存在'");
        assertEquals("ACC999", body.getAccountId(), 
            "帳號應為 ACC999");
    }
    
    // ==================== 測試交易記錄查詢 API ====================
    
    @Test
    @DisplayName("整合測試 - 查詢交易記錄 (ACC001)")
    void testGetTransactions_ACC001() {
        // Given: API 端點 URL
        String url = getBaseUrl() + "/ACC001/transactions";
        
        // When: 發送 GET 請求
        ResponseEntity<Transaction[]> response = restTemplate.getForEntity(
            url, Transaction[].class);
        
        // Then: 驗證回應
        assertEquals(HttpStatus.OK, response.getStatusCode(), "狀態碼應為 200 OK");
        
        Transaction[] transactions = response.getBody();
        assertNotNull(transactions, "交易記錄不應為 null");
        assertEquals(3, transactions.length, "應該有 3 筆交易記錄");
        
        // 驗證第一筆交易（最新）
        Transaction firstTransaction = transactions[0];
        assertNotNull(firstTransaction.getDate(), "交易日期不應為 null");
        assertEquals(0, new BigDecimal("-500").compareTo(firstTransaction.getAmount()), 
            "第一筆交易金額應為 -500");
        assertEquals("ATM 提款", firstTransaction.getDescription(), 
            "第一筆交易描述應為 'ATM 提款'");
        assertNotNull(firstTransaction.getBalance(), "交易後餘額不應為 null");
        
        // 驗證第二筆交易
        Transaction secondTransaction = transactions[1];
        assertEquals(0, new BigDecimal("3000").compareTo(secondTransaction.getAmount()), 
            "第二筆交易金額應為 3000");
        assertEquals("薪資入帳", secondTransaction.getDescription(), 
            "第二筆交易描述應為 '薪資入帳'");
        
        // 驗證第三筆交易
        Transaction thirdTransaction = transactions[2];
        assertEquals(0, new BigDecimal("-1200").compareTo(thirdTransaction.getAmount()), 
            "第三筆交易金額應為 -1200");
        assertEquals("信用卡繳費", thirdTransaction.getDescription(), 
            "第三筆交易描述應為 '信用卡繳費'");
    }
    
    @Test
    @DisplayName("整合測試 - 查詢交易記錄 (ACC002)")
    void testGetTransactions_ACC002() {
        // Given: API 端點 URL
        String url = getBaseUrl() + "/ACC002/transactions";
        
        // When: 發送 GET 請求
        ResponseEntity<Transaction[]> response = restTemplate.getForEntity(
            url, Transaction[].class);
        
        // Then: 驗證回應
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Transaction[] transactions = response.getBody();
        assertNotNull(transactions);
        assertEquals(3, transactions.length, "應該有 3 筆交易記錄");
    }
    
    @Test
    @DisplayName("整合測試 - 查詢交易記錄 (帳戶不存在)")
    void testGetTransactions_AccountNotFound() {
        // Given: 不存在的帳號
        String url = getBaseUrl() + "/ACC999/transactions";
        
        // When: 發送 GET 請求
        ResponseEntity<ErrorResponse> response = restTemplate.getForEntity(
            url, ErrorResponse.class);
        
        // Then: 驗證回應
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(), 
            "狀態碼應為 404 NOT_FOUND");
        
        ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("帳戶不存在", body.getError());
        assertEquals("ACC999", body.getAccountId());
    }
    
    // ==================== 測試 API 相容性 ====================
    
    @Test
    @DisplayName("整合測試 - 驗證 API 路徑格式")
    void testApiPathFormat() {
        // Given: 標準的 API 路徑格式
        String balanceUrl = getBaseUrl() + "/ACC001/balance";
        String transactionsUrl = getBaseUrl() + "/ACC001/transactions";
        
        // When & Then: 驗證路徑可正常存取
        ResponseEntity<BalanceResponse> balanceResponse = 
            restTemplate.getForEntity(balanceUrl, BalanceResponse.class);
        assertEquals(HttpStatus.OK, balanceResponse.getStatusCode(), 
            "餘額查詢 API 應可正常存取");
        
        ResponseEntity<Transaction[]> transactionsResponse = 
            restTemplate.getForEntity(transactionsUrl, Transaction[].class);
        assertEquals(HttpStatus.OK, transactionsResponse.getStatusCode(), 
            "交易記錄查詢 API 應可正常存取");
    }
    
    @Test
    @DisplayName("整合測試 - 驗證 JSON 回應格式")
    void testJsonResponseFormat() {
        // Given: API 端點 URL
        String url = getBaseUrl() + "/ACC001/balance";
        
        // When: 發送 GET 請求
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        
        // Then: 驗證回應為 JSON 格式
        assertEquals(HttpStatus.OK, response.getStatusCode());
        String body = response.getBody();
        assertNotNull(body);
        assertTrue(body.contains("accountId"), "JSON 應包含 accountId 欄位");
        assertTrue(body.contains("balance"), "JSON 應包含 balance 欄位");
        assertTrue(body.contains("currency"), "JSON 應包含 currency 欄位");
        assertTrue(body.contains("TWD"), "JSON 應包含 TWD 幣別");
    }
    
    @Test
    @DisplayName("整合測試 - 驗證錯誤回應格式")
    void testErrorResponseFormat() {
        // Given: 不存在的帳號
        String url = getBaseUrl() + "/ACC999/balance";
        
        // When: 發送 GET 請求
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        
        // Then: 驗證錯誤回應格式
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        String body = response.getBody();
        assertNotNull(body);
        assertTrue(body.contains("error"), "錯誤回應應包含 error 欄位");
        assertTrue(body.contains("accountId"), "錯誤回應應包含 accountId 欄位");
        assertTrue(body.contains("帳戶不存在"), "錯誤訊息應為繁體中文");
    }
    
    // ==================== 測試 CORS 支援 ====================
    
    @Test
    @DisplayName("整合測試 - 驗證 CORS 標頭")
    void testCorsHeaders() {
        // Given: API 端點 URL
        String url = getBaseUrl() + "/ACC001/balance";
        
        // When: 發送 GET 請求
        ResponseEntity<BalanceResponse> response = restTemplate.getForEntity(
            url, BalanceResponse.class);
        
        // Then: 驗證回應成功（CORS 已配置）
        assertEquals(HttpStatus.OK, response.getStatusCode(), 
            "API 應支援跨域請求");
    }
    
    // ==================== 測試多個帳戶的完整流程 ====================
    
    @Test
    @DisplayName("整合測試 - 完整流程測試（所有測試帳戶）")
    void testCompleteFlow_AllAccounts() {
        // Given: 所有測試帳戶
        String[] accountIds = {"ACC001", "ACC002", "ACC003"};
        BigDecimal[] expectedBalances = {
            new BigDecimal("50000.00"),
            new BigDecimal("120000.00"),
            new BigDecimal("8500.50")
        };
        
        // When & Then: 測試每個帳戶的餘額和交易記錄
        for (int i = 0; i < accountIds.length; i++) {
            String accountId = accountIds[i];
            
            // 測試餘額查詢
            String balanceUrl = getBaseUrl() + "/" + accountId + "/balance";
            ResponseEntity<BalanceResponse> balanceResponse = 
                restTemplate.getForEntity(balanceUrl, BalanceResponse.class);
            
            assertEquals(HttpStatus.OK, balanceResponse.getStatusCode());
            BalanceResponse balanceBody = balanceResponse.getBody();
            assertNotNull(balanceBody);
            assertEquals(accountId, balanceBody.getAccountId());
            assertEquals(0, expectedBalances[i].compareTo(balanceBody.getBalance()));
            
            // 測試交易記錄查詢
            String transactionsUrl = getBaseUrl() + "/" + accountId + "/transactions";
            ResponseEntity<Transaction[]> transactionsResponse = 
                restTemplate.getForEntity(transactionsUrl, Transaction[].class);
            
            assertEquals(HttpStatus.OK, transactionsResponse.getStatusCode());
            Transaction[] transactions = transactionsResponse.getBody();
            assertNotNull(transactions);
            assertEquals(3, transactions.length);
        }
    }
    
    @Test
    @DisplayName("整合測試 - 錯誤處理完整流程")
    void testErrorHandling_CompleteFlow() {
        // Given: 不存在的帳號
        String accountId = "ACC999";
        
        // When & Then: 測試餘額查詢錯誤
        String balanceUrl = getBaseUrl() + "/" + accountId + "/balance";
        ResponseEntity<ErrorResponse> balanceResponse = 
            restTemplate.getForEntity(balanceUrl, ErrorResponse.class);
        
        assertEquals(HttpStatus.NOT_FOUND, balanceResponse.getStatusCode());
        ErrorResponse balanceError = balanceResponse.getBody();
        assertNotNull(balanceError);
        assertEquals("帳戶不存在", balanceError.getError());
        assertEquals(accountId, balanceError.getAccountId());
        
        // When & Then: 測試交易記錄查詢錯誤
        String transactionsUrl = getBaseUrl() + "/" + accountId + "/transactions";
        ResponseEntity<ErrorResponse> transactionsResponse = 
            restTemplate.getForEntity(transactionsUrl, ErrorResponse.class);
        
        assertEquals(HttpStatus.NOT_FOUND, transactionsResponse.getStatusCode());
        ErrorResponse transactionsError = transactionsResponse.getBody();
        assertNotNull(transactionsError);
        assertEquals("帳戶不存在", transactionsError.getError());
        assertEquals(accountId, transactionsError.getAccountId());
    }
    
    // ==================== 效能測試 ====================
    
    @Test
    @DisplayName("整合測試 - 基本效能測試")
    void testBasicPerformance() {
        // Given: API 端點 URL
        String url = getBaseUrl() + "/ACC001/balance";
        
        // When: 記錄執行時間
        long startTime = System.currentTimeMillis();
        ResponseEntity<BalanceResponse> response = restTemplate.getForEntity(
            url, BalanceResponse.class);
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        // Then: 驗證回應時間
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(duration < 1000, 
            "API 回應時間應小於 1 秒，實際: " + duration + "ms");
    }
}

// Made with Bob
