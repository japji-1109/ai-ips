package com.aiips.repository;

import com.aiips.dto.PerformanceRecordDto;
import com.aiips.exception.FirebaseOperationException;
import com.aiips.integration.firebase.FirestoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Firestore repository for {@link PerformanceRecordDto} documents in the
 * {@code performance_records} collection.
 */
@Repository
@RequiredArgsConstructor
public class PerformanceRecordRepository {

    public static final String COLLECTION = "performance_records";

    private final FirestoreService firestoreService;

    public Optional<PerformanceRecordDto> findById(String id) {
        return firestoreService.getDocument(COLLECTION, id, PerformanceRecordDto.class);
    }

    public List<PerformanceRecordDto> findByUserId(String userId) {
        return firestoreService.queryCollection(COLLECTION, "userId", userId, PerformanceRecordDto.class);
    }

    public List<PerformanceRecordDto> findByUserIdAndCategoryId(String userId, String categoryId) {
        return firestoreService.queryCollectionMultiple(
                COLLECTION,
                Map.of("userId", userId, "categoryId", categoryId),
                PerformanceRecordDto.class);
    }

    public PerformanceRecordDto save(PerformanceRecordDto record) {
        if (record.getId() == null || record.getId().isBlank()) {
            String generatedId = firestoreService.createDocument(COLLECTION, record);
            record.setId(generatedId);
            firestoreService.setDocument(COLLECTION, generatedId, record);
        } else {
            firestoreService.setDocument(COLLECTION, record.getId(), record);
        }
        return record;
    }

    public void delete(String id) {
        firestoreService.deleteDocument(COLLECTION, id);
    }

    public List<PerformanceRecordDto> findByUserIdOrderByDate(String userId) {
        return findByUserIdOrderByDate(userId, true, 0);
    }

    public List<PerformanceRecordDto> findByUserIdOrderByDate(String userId, boolean descending, int limit) {
        try {
            return firestoreService.queryWithPagination(
                    COLLECTION,
                    "userId",
                    userId,
                    "date",
                    descending,
                    limit,
                    null,
                    PerformanceRecordDto.class);
        } catch (FirebaseOperationException ex) {
            Comparator<PerformanceRecordDto> cmp = Comparator.comparing(
                    r -> r.getDate() != null ? r.getDate() : "");
            if (descending) {
                cmp = cmp.reversed();
            }
            var stream = findByUserId(userId).stream().sorted(cmp);
            if (limit > 0) {
                stream = stream.limit(limit);
            }
            return stream.toList();
        }
    }
}
