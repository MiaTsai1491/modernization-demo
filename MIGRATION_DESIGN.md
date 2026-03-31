# .NET Core 到 Java/Spring Boot 遷移設計文件

## 📋 專案概述

**Issue:** [#1 將專案從.netcore 轉換為java 程式碼](https://github.com/MiaTsai1491/modernization-demo/issues/1)

**目標：** 將凱基銀行帳戶查詢 API 從 .NET Core 6.0 遷移至 Java/Spring Boot，確保功能完全一致、API 介面相容，並遵循 Java 最佳實踐。

**遷移範圍：**
- 原始專案：`dotnet-api/` (.NET Core 6.0)
- 目標專案：`java-api/` (Java 17 + Spring Boot 3.x)

---

## 🏗️ 架構設計

### 1. 專案結構對應

#### .NET Core 結構
```
dotnet-api/
├── Program.cs                 # 應用程式進入點
├── AccountController.cs       # REST API 控制器
├── AccountService.cs          # 業務邏輯服務
└── Account.API.csproj         # 專案配置
```

#### Java/Spring Boot 目標結構
```
java-api/
├── pom.xml                                    # Maven 專案配置
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── kgi/
        │           └── account/
        │               ├── AccountApplication.java      # Spring Boot 主程式
        │               ├── controller/
        │               │   └── AccountController.java   # REST API 控制器
        │               ├── service/
        │               │   └── AccountService.java      # 業務邏輯服務
        │               └── model/
        │                   ├── Transaction.java         # 交易資料模型
        │                   ├── BalanceResponse.java     # 餘額回應模型
        │                   └── ErrorResponse.java       # 錯誤回應模型
        └── resources/
            └── application.properties                   # 應用程式配置
```

### 2. 技術堆疊對應

| 功能 | .NET Core 6.0 | Java/Spring Boot |
|------|---------------|------------------|
| **框架** | ASP.NET Core | Spring Boot 3.2+ |
| **Java 版本** | - | Java 17 (LTS) |
| **建置工具** | .NET CLI | Maven 3.9+ |
| **Web 框架** | ASP.NET Core MVC | Spring Web MVC |
| **依賴注入** | 內建 DI Container | Spring IoC Container |
| **JSON 序列化** | System.Text.Json | Jackson |
| **HTTP 伺服器** | Kestrel | Embedded Tomcat |
| **預設埠號** | 5000 | 8080 |

---

## 🔄 核心元件轉換

### 1. 應用程式進入點

#### .NET Core: `Program.cs`
```csharp
var builder = WebApplication.CreateBuilder(args);
builder.Services.AddControllers();
builder.Services.AddSingleton<AccountService>();

var app = builder.Build();
app.UseCors(policy => policy.AllowAnyOrigin().AllowAnyMethod().AllowAnyHeader());
app.MapControllers();
app.Run();
```

#### Java/Spring Boot: `AccountApplication.java`
```java
@SpringBootApplication
public class AccountApplication {
    public static void main(String[] args) {
        SpringApplication.run(AccountApplication.class, args);
        System.out.println("凱基銀行帳戶查詢 API (Java/Spring Boot) 已啟動");
        System.out.println("API 端點：http://localhost:8080");
        System.out.println("測試：curl http://localhost:8080/api/account/ACC001/balance");
    }
}
```

**轉換要點：**
- `WebApplication.CreateBuilder()` → `@SpringBootApplication` 註解
- `AddSingleton<T>()` → `@Service` 註解（Spring 自動管理）
- `UseCors()` → `@CrossOrigin` 註解或 `WebMvcConfigurer`
- `MapControllers()` → Spring 自動掃描 `@RestController`

### 2. REST API 控制器

#### .NET Core: `AccountController.cs`
```csharp
[ApiController]
[Route("api/account")]
public class AccountController : ControllerBase
{
    private readonly AccountService _service;
    
    public AccountController(AccountService service)
    {
        _service = service;
    }
    
    [HttpGet("{accountId}/balance")]
    public IActionResult GetBalance(string accountId)
    {
        var balance = _service.GetBalance(accountId);
        if (balance == 0 && !_service.AccountExists(accountId))
        {
            return NotFound(new { error = "帳戶不存在", accountId });
        }
        return Ok(new { accountId, balance, currency = "TWD" });
    }
    
    [HttpGet("{accountId}/transactions")]
    public IActionResult GetTransactions(string accountId)
    {
        if (!_service.AccountExists(accountId))
        {
            return NotFound(new { error = "帳戶不存在", accountId });
        }
        var transactions = _service.GetRecentTransactions(accountId);
        return Ok(transactions);
    }
}
```

#### Java/Spring Boot: `AccountController.java`
```java
@RestController
@RequestMapping("/api/account")
@CrossOrigin(origins = "*")
public class AccountController {
    
    private final AccountService service;
    
    @Autowired
    public AccountController(AccountService service) {
        this.service = service;
    }
    
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<?> getBalance(@PathVariable String accountId) {
        if (!service.accountExists(accountId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("帳戶不存在", accountId));
        }
        BigDecimal balance = service.getBalance(accountId);
        return ResponseEntity.ok(new BalanceResponse(accountId, balance, "TWD"));
    }
    
    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<?> getTransactions(@PathVariable String accountId) {
        if (!service.accountExists(accountId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("帳戶不存在", accountId));
        }
        List<Transaction> transactions = service.getRecentTransactions(accountId);
        return ResponseEntity.ok(transactions);
    }
}
```

**轉換要點：**
- `[ApiController]` → `@RestController`
- `[Route("path")]` → `@RequestMapping("/path")`
- `[HttpGet("{id}")]` → `@GetMapping("/{id}")`
- `IActionResult` → `ResponseEntity<?>`
- `Ok(data)` → `ResponseEntity.ok(data)`
- `NotFound(data)` → `ResponseEntity.status(HttpStatus.NOT_FOUND).body(data)`
- 建構子注入使用 `@Autowired`（可選，Spring 4.3+ 單一建構子可省略）

### 3. 業務邏輯服務

#### .NET Core: `AccountService.cs`
```csharp
public class AccountService
{
    private static readonly Dictionary<string, decimal> _accounts = new()
    {
        { "ACC001", 50000.00m },
        { "ACC002", 120000.00m },
        { "ACC003", 8500.50m }
    };
    
    public decimal GetBalance(string accountId)
    {
        return _accounts.GetValueOrDefault(accountId, 0);
    }
    
    public bool AccountExists(string accountId)
    {
        return _accounts.ContainsKey(accountId);
    }
    
    public List<Transaction> GetRecentTransactions(string accountId)
    {
        var currentBalance = GetBalance(accountId);
        return new List<Transaction> { /* ... */ };
    }
}
```

#### Java/Spring Boot: `AccountService.java`
```java
@Service
public class AccountService {
    
    private static final Map<String, BigDecimal> accounts = new HashMap<>();
    
    static {
        accounts.put("ACC001", new BigDecimal("50000.00"));
        accounts.put("ACC002", new BigDecimal("120000.00"));
        accounts.put("ACC003", new BigDecimal("8500.50"));
    }
    
    public BigDecimal getBalance(String accountId) {
        return accounts.getOrDefault(accountId, BigDecimal.ZERO);
    }
    
    public boolean accountExists(String accountId) {
        return accounts.containsKey(accountId);
    }
    
    public List<Transaction> getRecentTransactions(String accountId) {
        BigDecimal currentBalance = getBalance(accountId);
        // 實作交易記錄邏輯
        return Arrays.asList(/* ... */);
    }
}
```

**轉換要點：**
- 類別加上 `@Service` 註解
- `Dictionary<K,V>` → `Map<K,V>`（使用 `HashMap`）
- `decimal` → `BigDecimal`（金融計算必須使用）
- `GetValueOrDefault()` → `getOrDefault()`
- `ContainsKey()` → `containsKey()`
- 方法命名改為 camelCase（Java 慣例）

### 4. 資料模型

#### .NET Core: `Transaction` (內嵌於 AccountService.cs)
```csharp
public class Transaction
{
    public DateTime Date { get; set; }
    public decimal Amount { get; set; }
    public string Description { get; set; } = string.Empty;
    public decimal Balance { get; set; }
}
```

#### Java/Spring Boot: `Transaction.java`
```java
public class Transaction {
    private LocalDateTime date;
    private BigDecimal amount;
    private String description;
    private BigDecimal balance;
    
    // 建構子
    public Transaction(LocalDateTime date, BigDecimal amount, 
                      String description, BigDecimal balance) {
        this.date = date;
        this.amount = amount;
        this.description = description;
        this.balance = balance;
    }
    
    // Getters and Setters
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
```

**轉換要點：**
- `DateTime` → `LocalDateTime`
- `decimal` → `BigDecimal`
- C# 屬性 → Java Getter/Setter
- 建議使用 Lombok `@Data` 註解簡化程式碼

---

## 📊 資料型別對應表

| .NET Core | Java | 說明 | 重要性 |
|-----------|------|------|--------|
| `decimal` | `BigDecimal` | 金額精度計算 | ⭐⭐⭐ 關鍵 |
| `DateTime` | `LocalDateTime` | 日期時間 | ⭐⭐ |
| `string` | `String` | 字串 | ⭐ |
| `Dictionary<K,V>` | `Map<K,V>` | 鍵值對集合 | ⭐⭐ |
| `List<T>` | `List<T>` | 列表 | ⭐⭐ |
| `IActionResult` | `ResponseEntity<?>` | HTTP 回應 | ⭐⭐⭐ |

**⚠️ 重要提醒：金融系統必須使用 `BigDecimal`**
- 避免使用 `double` 或 `float`（會有精度問題）
- 使用字串建構子：`new BigDecimal("50000.00")`
- 運算使用方法：`add()`, `subtract()`, `multiply()`, `divide()`

---

## 🎯 API 端點規格

### 1. 查詢帳戶餘額

**端點：** `GET /api/account/{accountId}/balance`

**路徑參數：**
- `accountId` (String): 帳戶編號

**成功回應 (200 OK):**
```json
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

**錯誤回應 (404 Not Found):**
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

**測試指令：**
```bash
curl http://localhost:8080/api/account/ACC001/balance
curl http://localhost:8080/api/account/ACC999/balance  # 測試錯誤處理
```

### 2. 查詢交易記錄

**端點：** `GET /api/account/{accountId}/transactions`

**路徑參數：**
- `accountId` (String): 帳戶編號

**成功回應 (200 OK):**
```json
[
  {
    "date": "2026-03-30T08:42:21",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000.00
  },
  {
    "date": "2026-03-29T08:42:21",
    "amount": 3000,
    "description": "薪資入帳",
    "balance": 50500.00
  },
  {
    "date": "2026-03-26T08:42:21",
    "amount": -1200,
    "description": "信用卡繳費",
    "balance": 47500.00
  }
]
```

**錯誤回應 (404 Not Found):**
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

**測試指令：**
```bash
curl http://localhost:8080/api/account/ACC001/transactions
curl http://localhost:8080/api/account/ACC999/transactions  # 測試錯誤處理
```

---

## 🧪 驗收標準 (Acceptance Criteria)

### ✅ 功能性需求

#### 1. API 端點相容性
- [ ] `GET /api/account/{accountId}/balance` 端點正常運作
- [ ] `GET /api/account/{accountId}/transactions` 端點正常運作
- [ ] 路徑參數 `{accountId}` 正確解析
- [ ] 支援 CORS（允許跨域請求）

#### 2. 回應格式一致性
- [ ] 餘額查詢回應包含 `accountId`, `balance`, `currency` 欄位
- [ ] 交易記錄回應為陣列，每筆包含 `date`, `amount`, `description`, `balance`
- [ ] JSON 欄位命名使用 camelCase（與 .NET 一致）
- [ ] 日期格式為 ISO 8601 格式

#### 3. 測試資料一致性
- [ ] ACC001 帳戶餘額為 50,000.00 TWD
- [ ] ACC002 帳戶餘額為 120,000.00 TWD
- [ ] ACC003 帳戶餘額為 8,500.50 TWD
- [ ] 交易記錄包含 3 筆模擬資料（ATM 提款、薪資入帳、信用卡繳費）

#### 4. 錯誤處理
- [ ] 不存在的帳號回傳 404 狀態碼
- [ ] 錯誤訊息包含 `error` 和 `accountId` 欄位
- [ ] 錯誤訊息為繁體中文「帳戶不存在」

#### 5. 業務邏輯正確性
- [ ] `accountExists()` 方法正確判斷帳戶是否存在
- [ ] `getBalance()` 方法回傳正確餘額
- [ ] `getRecentTransactions()` 方法回傳正確交易記錄
- [ ] 交易記錄按時間倒序排列（最新在前）

### ✅ 非功能性需求

#### 6. 程式碼品質
- [ ] 遵循 Java 命名慣例（camelCase 方法、PascalCase 類別）
- [ ] 使用 `BigDecimal` 處理金額（避免精度問題）
- [ ] 適當的存取修飾符（`private`, `public`）
- [ ] 程式碼註解清晰（中文說明業務邏輯）

#### 7. 架構設計
- [ ] Controller-Service 分層架構
- [ ] 依賴注入使用 Spring 管理
- [ ] 資料模型獨立於 Service 類別
- [ ] 回應模型（BalanceResponse, ErrorResponse）封裝

#### 8. 建置與執行
- [ ] Maven `pom.xml` 配置正確
- [ ] 使用 `mvn spring-boot:run` 可啟動應用程式
- [ ] 應用程式在 8080 埠號啟動
- [ ] 啟動時顯示中文提示訊息

#### 9. 測試驗證
- [ ] 使用 curl 測試所有端點成功
- [ ] 使用 Postman/Insomnia 測試成功
- [ ] 錯誤情境測試通過（不存在的帳號）
- [ ] 回應時間 < 100ms（本地測試）

### ✅ 文件完整性

#### 10. 專案文件
- [ ] `README.md` 包含專案說明
- [ ] 包含建置與執行指令
- [ ] 包含 API 測試範例
- [ ] 說明與 .NET 版本的對應關係

---

## 🚀 實作步驟

### Phase 1: 專案初始化
1. 建立 Maven 專案結構
2. 配置 `pom.xml`（Spring Boot 3.2+, Java 17）
3. 建立套件結構（controller, service, model）

### Phase 2: 核心功能實作
4. 實作 `AccountApplication.java`（主程式）
5. 實作 `AccountService.java`（業務邏輯）
6. 實作資料模型（Transaction, BalanceResponse, ErrorResponse）
7. 實作 `AccountController.java`（REST API）

### Phase 3: 配置與測試
8. 配置 `application.properties`（埠號、CORS）
9. 本地測試所有 API 端點
10. 驗證錯誤處理邏輯

### Phase 4: 文件與交付
11. 撰寫 `README.md`
12. 建立測試腳本
13. 程式碼審查與優化

---

## ⚠️ 注意事項與風險

### 1. 金額精度問題
**風險：** 使用 `double` 或 `float` 會導致精度誤差
**解決方案：** 強制使用 `BigDecimal`，並使用字串建構子

### 2. 日期時間處理
**風險：** 時區問題導致時間不一致
**解決方案：** 使用 `LocalDateTime`，避免時區轉換

### 3. JSON 序列化
**風險：** 欄位命名不一致（snake_case vs camelCase）
**解決方案：** 確認 Jackson 預設使用 camelCase

### 4. CORS 配置
**風險：** 前端無法呼叫 API
**解決方案：** 使用 `@CrossOrigin` 或全域配置

### 5. 埠號衝突
**風險：** .NET 使用 5000，Java 預設 8080
**解決方案：** 文件中明確說明埠號差異

---

## 📈 最佳化建議

### 1. 使用 Lombok 簡化程式碼
```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {
    private LocalDateTime date;
    private BigDecimal amount;
    private String description;
    private BigDecimal balance;
}
```

### 2. 使用 Record 類別（Java 17+）
```java
public record BalanceResponse(
    String accountId,
    BigDecimal balance,
    String currency
) {}
```

### 3. 全域 CORS 配置
```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE");
    }
}
```

### 4. 全域例外處理
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAccountNotFound(
        AccountNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse(ex.getMessage(), ex.getAccountId()));
    }
}
```

### 5. 使用 Spring Boot Actuator
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

---

## 📚 參考資源

### 官方文件
- [Spring Boot 官方文件](https://spring.io/projects/spring-boot)
- [Spring Web MVC](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Java BigDecimal API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/math/BigDecimal.html)

### 遷移指南
- [從 .NET 遷移到 Java](https://learn.microsoft.com/en-us/dotnet/architecture/modernize-desktop/example-migration)
- [ASP.NET Core vs Spring Boot](https://stackshare.io/stackups/aspnet-core-vs-spring-boot)

---

## ✅ 驗收檢查清單

在完成遷移後，請確認以下項目：

- [ ] 所有 API 端點回應與 .NET 版本一致
- [ ] 測試資料完全相同
- [ ] 錯誤處理行為一致
- [ ] 程式碼遵循 Java 最佳實踐
- [ ] 文件完整且清晰
- [ ] 可使用 Maven 成功建置
- [ ] 可正常啟動並回應請求
- [ ] 通過所有功能測試
- [ ] 通過所有錯誤情境測試
- [ ] 效能符合預期（回應時間 < 100ms）

---

**文件版本：** 1.0  
**建立日期：** 2026-03-31  
**最後更新：** 2026-03-31  
**負責人：** Bob AI  
**審核狀態：** 待審核