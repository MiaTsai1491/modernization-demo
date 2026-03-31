# 帳戶查詢 API (Java/Spring Boot 版本)

## 📋 專案說明

這是從 .NET Core 遷移到 Java/Spring Boot 的版本，完整保留了原始 API 的功能與介面。此專案展示了如何將 ASP.NET Core 應用程式成功遷移到 Spring Boot，同時維持 API 相容性。

**原始專案：** `../dotnet-api/` (.NET Core 6.0)  
**遷移專案：** `./` (Java 17 + Spring Boot 3.2)

## 🏗️ 專案結構

```
java-api/
├── pom.xml                                          # Maven 專案配置
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── kgi/
        │           └── account/
        │               ├── AccountApplication.java           # Spring Boot 主程式
        │               ├── controller/
        │               │   └── AccountController.java        # REST API 控制器
        │               ├── service/
        │               │   └── AccountService.java           # 業務邏輯服務
        │               └── model/
        │                   ├── Transaction.java              # 交易資料模型
        │                   ├── BalanceResponse.java          # 餘額回應模型
        │                   └── ErrorResponse.java            # 錯誤回應模型
        └── resources/
            └── application.properties                        # 應用程式配置
```

## 🔄 與 .NET Core 版本的對應關係

| .NET Core | Java/Spring Boot | 說明 |
|-----------|------------------|------|
| `Program.cs` | `AccountApplication.java` | 應用程式進入點 |
| `AccountController.cs` | `AccountController.java` | REST API 控制器 |
| `AccountService.cs` | `AccountService.java` | 業務邏輯服務 |
| `Transaction` (內嵌) | `Transaction.java` | 交易資料模型 |
| 匿名物件回應 | `BalanceResponse.java` | 餘額回應模型 |
| 匿名物件回應 | `ErrorResponse.java` | 錯誤回應模型 |
| `Account.API.csproj` | `pom.xml` | 專案配置檔 |

## 🚀 快速開始

### 環境需求

- **Java：** JDK 17 或更高版本
- **Maven：** 3.6 或更高版本
- **作業系統：** Windows / macOS / Linux

### 安裝與執行

1. **確認 Java 版本**
   ```bash
   java -version
   # 應顯示 Java 17 或更高版本
   ```

2. **確認 Maven 版本**
   ```bash
   mvn -version
   # 應顯示 Maven 3.6 或更高版本
   ```

3. **建置專案**
   ```bash
   cd java-api
   mvn clean install
   ```

4. **啟動應用程式**
   ```bash
   mvn spring-boot:run
   ```

5. **驗證啟動成功**
   
   當您看到以下訊息時，表示應用程式已成功啟動：
   ```
   ============================================================
   凱基銀行帳戶查詢 API (Java/Spring Boot) 已啟動
   API 端點：http://localhost:8080
   測試指令：
     curl http://localhost:8080/api/account/ACC001/balance
     curl http://localhost:8080/api/account/ACC001/transactions
   ============================================================
   ```

## 📡 API 端點

### 1. 查詢帳戶餘額

**端點：** `GET /api/account/{accountId}/balance`

**範例請求：**
```bash
curl http://localhost:8080/api/account/ACC001/balance
```

**成功回應 (200 OK)：**
```json
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

**錯誤回應 (404 Not Found)：**
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

### 2. 查詢交易記錄

**端點：** `GET /api/account/{accountId}/transactions`

**範例請求：**
```bash
curl http://localhost:8080/api/account/ACC001/transactions
```

**成功回應 (200 OK)：**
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

## 🧪 測試資料

專案使用記憶體內的 Map 模擬帳戶資料：

| 帳號 | 戶名 | 餘額 (TWD) |
|------|------|-----------|
| ACC001 | 張先生 | 50,000.00 |
| ACC002 | 李小姐 | 120,000.00 |
| ACC003 | 王先生 | 8,500.50 |

## 🔧 技術堆疊

- **框架：** Spring Boot 3.2.3
- **Java 版本：** Java 17 (LTS)
- **建置工具：** Maven 3.9+
- **Web 框架：** Spring Web MVC
- **依賴注入：** Spring IoC Container
- **JSON 序列化：** Jackson
- **程式碼簡化：** Lombok
- **監控：** Spring Boot Actuator

## 📊 關鍵技術決策

### 1. 金額處理使用 BigDecimal

**原因：** 金融系統必須確保精度，避免浮點數運算誤差

```java
// ✅ 正確：使用 BigDecimal
private static final Map<String, BigDecimal> accounts = new HashMap<>();
accounts.put("ACC001", new BigDecimal("50000.00"));

// ❌ 錯誤：不要使用 double
// private static final Map<String, Double> accounts = new HashMap<>();
// accounts.put("ACC001", 50000.00);  // 可能有精度問題
```

### 2. 日期時間使用 LocalDateTime

**原因：** 避免時區轉換問題，與 .NET Core 的 DateTime 行為一致

```java
// ✅ 正確：使用 LocalDateTime
private LocalDateTime date;

// ❌ 避免：使用 Date 或 Timestamp（有時區問題）
// private Date date;
```

### 3. 使用 Lombok 簡化程式碼

**原因：** 減少樣板程式碼，提高可讀性

```java
// 使用 Lombok 前
public class Transaction {
    private LocalDateTime date;
    
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    // ... 更多 getter/setter
}

// 使用 Lombok 後
@Data
public class Transaction {
    private LocalDateTime date;
    // Lombok 自動產生 getter/setter
}
```

## 🔍 與 .NET Core 版本的差異

### 1. 埠號不同

- **.NET Core：** 預設 `5000`
- **Java/Spring Boot：** 預設 `8080`

### 2. 啟動方式不同

- **.NET Core：** `dotnet run`
- **Java/Spring Boot：** `mvn spring-boot:run`

### 3. 配置檔格式不同

- **.NET Core：** `appsettings.json` (JSON 格式)
- **Java/Spring Boot：** `application.properties` (Properties 格式)

### 4. 依賴注入語法不同

- **.NET Core：** `builder.Services.AddSingleton<AccountService>()`
- **Java/Spring Boot：** `@Service` 註解

## 🧪 測試指令

### 測試餘額查詢（成功情境）
```bash
curl http://localhost:8080/api/account/ACC001/balance
curl http://localhost:8080/api/account/ACC002/balance
curl http://localhost:8080/api/account/ACC003/balance
```

### 測試餘額查詢（錯誤情境）
```bash
curl http://localhost:8080/api/account/ACC999/balance
# 應回傳 404 錯誤
```

### 測試交易記錄查詢（成功情境）
```bash
curl http://localhost:8080/api/account/ACC001/transactions
curl http://localhost:8080/api/account/ACC002/transactions
curl http://localhost:8080/api/account/ACC003/transactions
```

### 測試交易記錄查詢（錯誤情境）
```bash
curl http://localhost:8080/api/account/ACC999/transactions
# 應回傳 404 錯誤
```

### 使用 Postman 測試

1. 匯入以下 URL 到 Postman
2. 設定 Method 為 `GET`
3. 發送請求並檢查回應

```
GET http://localhost:8080/api/account/ACC001/balance
GET http://localhost:8080/api/account/ACC001/transactions
```

## 📈 監控端點

Spring Boot Actuator 提供以下監控端點：

- **健康檢查：** http://localhost:8080/actuator/health
- **應用程式資訊：** http://localhost:8080/actuator/info

## 🐛 常見問題

### Q1: 啟動時出現 "Port 8080 already in use" 錯誤

**解決方案：** 修改 `application.properties` 中的埠號

```properties
server.port=8081
```

### Q2: Maven 建置失敗

**解決方案：** 清除 Maven 快取並重新建置

```bash
mvn clean
mvn install
```

### Q3: 找不到 Java 17

**解決方案：** 確認 JAVA_HOME 環境變數設定正確

```bash
# Windows
echo %JAVA_HOME%

# macOS/Linux
echo $JAVA_HOME
```

## 📚 延伸閱讀

- [Spring Boot 官方文件](https://spring.io/projects/spring-boot)
- [Spring Web MVC](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Maven 官方文件](https://maven.apache.org/guides/)
- [Lombok 官方文件](https://projectlombok.org/)

## 📝 遷移檢查清單

- [x] API 端點路徑完全相同
- [x] 回應格式完全相同
- [x] 測試資料完全相同
- [x] 業務邏輯完全相同
- [x] 錯誤處理行為一致
- [x] 使用 BigDecimal 處理金額
- [x] 使用 LocalDateTime 處理日期
- [x] 支援 CORS 跨域請求
- [x] 程式碼註解清晰
- [x] 遵循 Java 命名慣例

## 🎯 下一步

1. ✅ 完成基本功能遷移
2. ⏳ 新增單元測試
3. ⏳ 新增整合測試
4. ⏳ 實作資料庫持久化
5. ⏳ 新增 API 文件（Swagger/OpenAPI）
6. ⏳ 實作安全性機制（JWT）

---

**專案狀態：** ✅ 遷移完成  
**版本：** 1.0.0  
**最後更新：** 2026-03-31  
**維護者：** Bob AI
