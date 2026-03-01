package com.securevault.model.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VaultEntryResponse {

    private Long id;
    private String title;
    private String category;
    private String content;
    private String url;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
