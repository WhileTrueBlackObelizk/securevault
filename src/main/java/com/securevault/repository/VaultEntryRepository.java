package com.securevault.repository;

import com.securevault.model.VaultEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface VaultEntryRepository extends JpaRepository<VaultEntry, Long> {

    List<VaultEntry> findByUserIdOrderByUpdatedAtDesc(Long userId);

    List<VaultEntry> findByUserIdAndCategoryOrderByUpdatedAtDesc(Long userId, String category);

    Optional<VaultEntry> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);
}
