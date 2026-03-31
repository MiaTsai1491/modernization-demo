package com.kgi.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 凱基銀行帳戶查詢 API - Spring Boot 主程式
 * 
 * 這是從 .NET Core 遷移到 Java/Spring Boot 的版本
 * 對應原始的 Program.cs
 */
@SpringBootApplication
public class AccountApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccountApplication.class, args);
        
        // 啟動訊息（對應 .NET Core 的 Console.WriteLine）
        System.out.println("=".repeat(60));
        System.out.println("凱基銀行帳戶查詢 API (Java/Spring Boot) 已啟動");
        System.out.println("API 端點：http://localhost:8080");
        System.out.println("測試指令：");
        System.out.println("  curl http://localhost:8080/api/account/ACC001/balance");
        System.out.println("  curl http://localhost:8080/api/account/ACC001/transactions");
        System.out.println("=".repeat(60));
    }
}

// Made with Bob
