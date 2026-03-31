## 📋 .NET Core 到 Java/Spring Boot 遷移設計文件已完成

我已經根據現有的 .NET Core 程式碼分析，產生了完整的遷移設計文件。

### 📄 設計文件位置
- **檔案路徑：** `MIGRATION_DESIGN.md`
- **文件版本：** 1.0
- **建立日期：** 2026-03-31

### 🎯 文件內容概要

#### 1. 架構設計
- 完整的專案結構對應（.NET → Java/Spring Boot）
- 技術堆疊對應表
- 核心元件轉換說明

#### 2. 程式碼轉換指南
- **應用程式進入點：** `Program.cs` → `AccountApplication.java`
- **REST API 控制器：** `AccountController.cs` → `AccountController.java`
- **業務邏輯服務：** `AccountService.cs` → `AccountService.java`
- **資料模型：** `Transaction` 類別轉換

#### 3. 資料型別對應
| .NET Core | Java | 重要性 |
|-----------|------|--------|
| `decimal` | `BigDecimal` | ⭐⭐⭐ 關鍵 |
| `DateTime` | `LocalDateTime` | ⭐⭐ |
| `Dictionary<K,V>` | `Map<K,V>` | ⭐⭐ |
| `IActionResult` | `ResponseEntity<?>` | ⭐⭐⭐ |

#### 4. API 端點規格
✅ **GET /api/account/{accountId}/balance** - 查詢帳戶餘額  
✅ **GET /api/account/{accountId}/transactions** - 查詢交易記錄

#### 5. 驗收標準（共 10 大類、40+ 檢查項目）
- ✅ **功能性需求**：API 端點、回應格式、測試資料、錯誤處理、業務邏輯
- ✅ **非功能性需求**：程式碼品質、架構設計、建置執行、測試驗證
- ✅ **文件完整性**：專案文件、建置指令、API 測試範例

#### 6. 實作步驟（4 個階段）
- **Phase 1:** 專案初始化（Maven、套件結構）
- **Phase 2:** 核心功能實作（Application、Service、Model、Controller）
- **Phase 3:** 配置與測試（application.properties、API 測試）
- **Phase 4:** 文件與交付（README、測試腳本、程式碼審查）

#### 7. 最佳化建議
- 使用 **Lombok** 簡化程式碼（`@Data`, `@AllArgsConstructor`）
- 使用 **Record 類別**（Java 17+）作為回應模型
- 實作**全域 CORS 配置**（`WebMvcConfigurer`）
- 實作**全域例外處理**（`@RestControllerAdvice`）
- 整合 **Spring Boot Actuator** 進行監控

### ⚠️ 關鍵注意事項

1. **金額精度問題**
   - ❌ 不可使用 `double` 或 `float`（會有精度誤差）
   - ✅ 必須使用 `BigDecimal`
   - ✅ 使用字串建構子：`new BigDecimal("50000.00")`

2. **日期時間處理**
   - ✅ 使用 `LocalDateTime` 避免時區問題
   - ✅ JSON 序列化為 ISO 8601 格式

3. **CORS 配置**
   - ✅ 確保前端可正常呼叫 API
   - ✅ 使用 `@CrossOrigin` 或全域配置

4. **埠號差異**
   - .NET Core：預設 `5000`
   - Java/Spring Boot：預設 `8080`

### 📊 測試資料一致性

| 帳號 | 戶名 | 餘額 (TWD) |
|------|------|-----------|
| ACC001 | 張先生 | 50,000.00 |
| ACC002 | 李小姐 | 120,000.00 |
| ACC003 | 王先生 | 8,500.50 |

**交易記錄：** 每個帳戶包含 3 筆模擬交易（ATM 提款、薪資入帳、信用卡繳費）

### 📚 下一步行動

1. ✅ **審查設計文件** - 確認架構設計與驗收標準
2. ⏳ **開始實作** - 根據設計文件建立 Java/Spring Boot 專案
3. ⏳ **執行測試** - 驗證所有 API 端點與錯誤處理
4. ⏳ **完成遷移** - 通過所有驗收標準後關閉此 Issue

---

**📖 完整設計文件請查閱：** [`MIGRATION_DESIGN.md`](../../blob/main/MIGRATION_DESIGN.md)

**🔗 Issue 連結：** https://github.com/MiaTsai1491/modernization-demo/issues/1