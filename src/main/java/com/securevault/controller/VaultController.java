package com.securevault.controller;

import com.securevault.model.dto.*;
import com.securevault.service.VaultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vault")
@RequiredArgsConstructor
public class VaultController {

    private final VaultService vaultService;

    @PostMapping
    public ResponseEntity<VaultEntryResponse> create(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody VaultEntryRequest request
    ) {
        return ResponseEntity.ok(vaultService.createEntry(user.getUsername(), request));
    }

    @GetMapping
    public ResponseEntity<List<VaultEntryResponse>> getAll(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false) String category
    ) {
        List<VaultEntryResponse> entries = (category != null && !category.isBlank())
                ? vaultService.getEntriesByCategory(user.getUsername(), category)
                : vaultService.getAllEntries(user.getUsername());
        return ResponseEntity.ok(entries);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VaultEntryResponse> getOne(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(vaultService.getEntry(user.getUsername(), id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VaultEntryResponse> update(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody VaultEntryRequest request
    ) {
        return ResponseEntity.ok(vaultService.updateEntry(user.getUsername(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id
    ) {
        vaultService.deleteEntry(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }
}
