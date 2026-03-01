package com.securevault;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SecureVault — Encrypted Password & Notes Manager.
 *
 * <p>A locally hosted, zero-knowledge vault that encrypts every entry with
 * AES-256-GCM before it ever reaches the database. Authentication is handled
 * via JWT tokens and passwords are hashed with BCrypt.</p>
 *
 * @author SecureVault
 * @version 1.0.0
 */
@SpringBootApplication
public class SecureVaultApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecureVaultApplication.class, args);
    }
}
