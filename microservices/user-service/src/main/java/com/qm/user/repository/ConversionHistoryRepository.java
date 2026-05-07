package com.qm.user.repository;

import com.qm.user.model.ConversionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for ConversionHistory.
 */
@Repository
public interface ConversionHistoryRepository extends JpaRepository<ConversionHistory, Long> {

    /** Find all history records for a specific user. */
    List<ConversionHistory> findByUserId(Long userId);

    /** Find history records for a user filtered by type. */
    List<ConversionHistory> findByUserIdAndType(Long userId, String type);
}
