package com.aiips.integration.firebase;

import com.aiips.exception.FirebaseOperationException;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.Transaction;
import com.google.cloud.firestore.WriteBatch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;

/**
 * Generic Firestore data-access service wrapping the Firebase Admin
 * {@link Firestore} client with synchronous, exception-safe CRUD, query,
 * pagination, batch, and transaction operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FirestoreService {

    private final Firestore firestore;

    /**
     * Fetches a single document by collection and document ID.
     */
    public <T> Optional<T> getDocument(String collection, String docId, Class<T> clazz) {
        try {
            DocumentSnapshot snapshot = get(firestore.collection(collection).document(docId).get());
            if (!snapshot.exists()) {
                return Optional.empty();
            }
            return Optional.ofNullable(snapshot.toObject(clazz));
        } catch (FirebaseOperationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new FirebaseOperationException(
                    "Failed to get document '" + docId + "' from collection '" + collection + "'.", ex);
        }
    }

    /**
     * Fetches all documents in a collection.
     */
    public <T> List<T> getCollection(String collection, Class<T> clazz) {
        QuerySnapshot snapshot = get(firestore.collection(collection).get());
        return mapQuerySnapshot(snapshot, clazz);
    }

    /**
     * Queries a collection where {@code field} equals {@code value}.
     */
    public <T> List<T> queryCollection(String collection, String field, Object value, Class<T> clazz) {
        Query query = firestore.collection(collection).whereEqualTo(field, value);
        QuerySnapshot snapshot = get(query.get());
        return mapQuerySnapshot(snapshot, clazz);
    }

    /**
     * Queries a collection matching all equality filters in {@code filters}.
     */
    public <T> List<T> queryCollectionMultiple(String collection, Map<String, Object> filters, Class<T> clazz) {
        Query query = firestore.collection(collection);
        if (filters != null) {
            for (Map.Entry<String, Object> entry : filters.entrySet()) {
                query = query.whereEqualTo(entry.getKey(), entry.getValue());
            }
        }
        QuerySnapshot snapshot = get(query.get());
        return mapQuerySnapshot(snapshot, clazz);
    }

    /**
     * Queries a collection with optional equality filter, ordering, cursor pagination, and limit.
     */
    public <T> List<T> queryWithPagination(
            String collection,
            String filterField,
            Object filterValue,
            String orderBy,
            boolean descending,
            int limit,
            String startAfterDocId,
            Class<T> clazz) {
        CollectionReference collectionRef = firestore.collection(collection);
        Query query = collectionRef;

        if (filterField != null && !filterField.isBlank() && filterValue != null) {
            query = query.whereEqualTo(filterField, filterValue);
        }

        if (orderBy != null && !orderBy.isBlank()) {
            Query.Direction direction = descending ? Query.Direction.DESCENDING : Query.Direction.ASCENDING;
            query = query.orderBy(orderBy, direction);
        }

        if (startAfterDocId != null && !startAfterDocId.isBlank()) {
            DocumentSnapshot cursorSnapshot = get(collectionRef.document(startAfterDocId).get());
            if (cursorSnapshot.exists()) {
                query = query.startAfter(cursorSnapshot);
            }
        }

        if (limit > 0) {
            query = query.limit(limit);
        }

        QuerySnapshot snapshot = get(query.get());
        return mapQuerySnapshot(snapshot, clazz);
    }

    /**
     * Creates a new document with an auto-generated ID and returns that ID.
     */
    public String createDocument(String collection, Object data) {
        DocumentReference docRef = firestore.collection(collection).document();
        get(docRef.set(data));
        log.debug("Created document '{}' in collection '{}'.", docRef.getId(), collection);
        return docRef.getId();
    }

    /**
     * Creates or overwrites a document with the specified ID.
     */
    public void setDocument(String collection, String docId, Object data) {
        DocumentReference docRef = firestore.collection(collection).document(docId);
        get(docRef.set(data));
        log.debug("Set document '{}' in collection '{}'.", docId, collection);
    }

    /**
     * Partially updates fields on an existing document.
     */
    public void updateDocument(String collection, String docId, Map<String, Object> updates) {
        if (updates == null || updates.isEmpty()) {
            return;
        }
        DocumentReference docRef = firestore.collection(collection).document(docId);
        get(docRef.update(updates));
        log.debug("Updated document '{}' in collection '{}'.", docId, collection);
    }

    /**
     * Deletes a document by ID.
     */
    public void deleteDocument(String collection, String docId) {
        DocumentReference docRef = firestore.collection(collection).document(docId);
        get(docRef.delete());
        log.debug("Deleted document '{}' from collection '{}'.", docId, collection);
    }

    /**
     * Checks whether at least one document exists where {@code field} equals {@code value}.
     */
    public boolean documentExists(String collection, String field, Object value) {
        QuerySnapshot snapshot = get(
                firestore.collection(collection).whereEqualTo(field, value).limit(1).get());
        return !snapshot.isEmpty();
    }

    /**
     * Creates a new Firestore {@link WriteBatch}.
     */
    public WriteBatch createBatch() {
        return firestore.batch();
    }

    /**
     * Executes a function inside a Firestore {@link Transaction}.
     */
    public <T> T runTransaction(Function<Transaction, T> function) {
        ApiFuture<T> future = firestore.runTransaction(function::apply);
        return get(future);
    }

    private <T> List<T> mapQuerySnapshot(QuerySnapshot snapshot, Class<T> clazz) {
        List<QueryDocumentSnapshot> documents = snapshot.getDocuments();
        List<T> results = new ArrayList<>(documents.size());
        for (QueryDocumentSnapshot document : documents) {
            T item = document.toObject(clazz);
            if (item != null) {
                results.add(item);
            }
        }
        return results;
    }

    private <R> R get(ApiFuture<R> future) {
        try {
            return future.get();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new FirebaseOperationException("Firestore operation was interrupted.", ex);
        } catch (ExecutionException ex) {
            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
            throw new FirebaseOperationException("Firestore operation failed: " + cause.getMessage(), cause);
        }
    }
}
