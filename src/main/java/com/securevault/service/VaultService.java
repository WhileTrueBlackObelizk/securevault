package com.securevault.service;

import com.securevault.exception.ResourceNotFoundException;
import com.securevault.model.User;
import com.securevault.model.VaultEntry;
import com.securevault.model.dto.*;
import com.securevault.repository.UserRepository;
import com.securevault.repository.VaultEntryRepository;
import com.securevault.service.EncryptionService.EncryptedPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Core business logic for vault entries.
 * All sensitive content is encrypted before persistence and
 * decrypted on retrieval — the database never stores plaintext.
 */
@Service
@RequiredArgsConstructor
public class VaultService {

    private final VaultEntryRepository entryRepository;
    private final UserRepository userRepository;
    private final EncryptionService encryptionService;

    /**
     * Creates a new encrypted vault entry for the given user.
     */
    @Transactional
    public VaultEntryResponse createEntry(String username, VaultEntryRequest request) {
        User user = findUser(username);

        EncryptedPayload payload = encryptionService.encrypt(request.getContent());

        VaultEntry entry = VaultEntry.builder()
                .title(request.getTitle())
                .category(request.getCategory())
                .encryptedData(payload.ciphertext())
                .iv(payload.iv())
                .url(request.getUrl())
                .user(user)
                .build();

        entry = entryRepository.save(entry);
        return toResponse(entry, request.getContent());
    }

    /**
     * Returns all entries belonging to a user, decrypting each one.
     */
    @Transactional(readOnly = true)
    public List<VaultEntryResponse> getAllEntries(String username) {
        User user = findUser(username);
        return entryRepository.findByUserIdOrderByUpdatedAtDesc(user.getId())
                .stream()
                .map(this::toDecryptedResponse)
                .toList();
    }

    /**
     * Returns entries filtered by category.
     */
    @Transactional(readOnly = true)
    public List<VaultEntryResponse> getEntriesByCategory(String username, String category) {
        User user = findUser(username);
        return entryRepository.findByUserIdAndCategoryOrderByUpdatedAtDesc(user.getId(), category)
                .stream()
                .map(this::toDecryptedResponse)
                .toList();
    }

    /**
     * Returns a single decrypted entry.
     */
    @Transactional(readOnly = true)
    public VaultEntryResponse getEntry(String username, Long entryId) {
        User user = findUser(username);
        VaultEntry entry = entryRepository.findByIdAndUserId(entryId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Entry not found"));
        return toDecryptedResponse(entry);
    }

    /**
     * Updates an existing entry, re-encrypting the content.
     */
    @Transactional
    public VaultEntryResponse updateEntry(String username, Long entryId, VaultEntryRequest request) {
        User user = findUser(username);
        VaultEntry entry = entryRepository.findByIdAndUserId(entryId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Entry not found"));

        EncryptedPayload payload = encryptionService.encrypt(request.getContent());

        entry.setTitle(request.getTitle());
        entry.setCategory(request.getCategory());
        entry.setEncryptedData(payload.ciphertext());
        entry.setIv(payload.iv());
        entry.setUrl(request.getUrl());

        entry = entryRepository.save(entry);
        return toResponse(entry, request.getContent());
    }

    /**
     * Permanently deletes a vault entry.
     */
    @Transactional
    public void deleteEntry(String username, Long entryId) {
        User user = findUser(username);
        VaultEntry entry = entryRepository.findByIdAndUserId(entryId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Entry not found"));
        entryRepository.delete(entry);
    }

    // ── Helpers ────────────────────────────────────────────────────────

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private VaultEntryResponse toDecryptedResponse(VaultEntry entry) {
        String decrypted = encryptionService.decrypt(entry.getEncryptedData(), entry.getIv());
        return toResponse(entry, decrypted);
    }

    private VaultEntryResponse toResponse(VaultEntry entry, String content) {
        return VaultEntryResponse.builder()
                .id(entry.getId())
                .title(entry.getTitle())
                .category(entry.getCategory())
                .content(content)
                .url(entry.getUrl())
                .createdAt(entry.getCreatedAt())
                .updatedAt(entry.getUpdatedAt())
                .build();
    }
}
