package com.securevault.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * A single vault entry — passwords, notes, or credentials.
 * The {@code encryptedData} field stores AES-256-GCM ciphertext;
 * plaintext never touches the database.
 */
@Entity
@Table(name = "vault_entries")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VaultEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 30)
    private String category;

    @Lob
    @Column(name = "encrypted_data", nullable = false)
    private String encryptedData;

    @Column(name = "iv", nullable = false)
    private String iv;

    @Column(length = 200)
    private String url;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
