package com.kgi.account.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 錯誤回應模型
 * 
 * 對應 .NET Core 的匿名物件回應：
 * new { error = "帳戶不存在", accountId }
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {
    
    /**
     * 錯誤訊息
     */
    private String error;
    
    /**
     * 相關的帳戶編號
     */
    private String accountId;
}

// Made with Bob
