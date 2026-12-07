package com.his.medcenter.pharmacy.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain entity representing an immutable inventory movement audit record
 * for a {@link Stock} batch.
 */
public class StockMovement {

    private final StockMovementId id;
    private final StockId stockId;
    private final StockMovementType movementType;

    private final int quantity;

    private final int quantityOnHandBefore;
    private final int quantityOnHandAfter;

    private final int quantityReservedBefore;
    private final int quantityReservedAfter;

    private final String reason;

    private final String referenceId;
    private final String referenceType;

    private final UUID performedBy;
    private final String notes;

    private final LocalDateTime createdAt;

    private StockMovement(
            StockMovementId id,
            StockId stockId,
            StockMovementType movementType,
            int quantity,
            int quantityOnHandBefore,
            int quantityOnHandAfter,
            int quantityReservedBefore,
            int quantityReservedAfter,
            String reason,
            String referenceId,
            String referenceType,
            UUID performedBy,
            String notes,
            LocalDateTime createdAt) {
        this.id = id;
        this.stockId = Objects.requireNonNull(stockId, "Stock ID cannot be null");
        this.movementType = Objects.requireNonNull(movementType, "Movement type cannot be null");

        if (quantity <= 0) {
            throw new IllegalArgumentException("Movement quantity must be positive");
        }

        if (quantityOnHandBefore < 0 || quantityOnHandAfter < 0
                || quantityReservedBefore < 0 || quantityReservedAfter < 0) {
            throw new IllegalArgumentException("Stock quantities cannot be negative");
        }

        if (quantityReservedBefore > quantityOnHandBefore
                || quantityReservedAfter > quantityOnHandAfter) {
            throw new IllegalArgumentException(
                    "Reserved quantity cannot exceed on-hand quantity");
        }

        this.quantity = quantity;
        this.quantityOnHandBefore = quantityOnHandBefore;
        this.quantityOnHandAfter = quantityOnHandAfter;
        this.quantityReservedBefore = quantityReservedBefore;
        this.quantityReservedAfter = quantityReservedAfter;

        this.reason = reason != null ? reason.trim() : null;
        this.referenceId = referenceId != null ? referenceId.trim() : null;
        this.referenceType = referenceType != null ? referenceType.trim() : null;
        this.performedBy = performedBy;
        this.notes = notes != null ? notes.trim() : null;

        this.createdAt = Objects.requireNonNull(createdAt, "Created timestamp cannot be null");
    }

    public static StockMovement create(
            StockId stockId,
            StockMovementType movementType,
            int quantity,
            int quantityOnHandBefore,
            int quantityOnHandAfter,
            int quantityReservedBefore,
            int quantityReservedAfter,
            String reason,
            String referenceId,
            String referenceType,
            UUID performedBy,
            String notes) {
        return new StockMovement(
                null,
                stockId,
                movementType,
                quantity,
                quantityOnHandBefore,
                quantityOnHandAfter,
                quantityReservedBefore,
                quantityReservedAfter,
                reason,
                referenceId,
                referenceType,
                performedBy,
                notes,
                LocalDateTime.now());
    }

    public static StockMovement reconstitute(
            StockMovementId id,
            StockId stockId,
            StockMovementType movementType,
            int quantity,
            int quantityOnHandBefore,
            int quantityOnHandAfter,
            int quantityReservedBefore,
            int quantityReservedAfter,
            String reason,
            String referenceId,
            String referenceType,
            UUID performedBy,
            String notes,
            LocalDateTime createdAt) {
        Objects.requireNonNull(id, "Stock movement ID cannot be null");

        return new StockMovement(
                id,
                stockId,
                movementType,
                quantity,
                quantityOnHandBefore,
                quantityOnHandAfter,
                quantityReservedBefore,
                quantityReservedAfter,
                reason,
                referenceId,
                referenceType,
                performedBy,
                notes,
                createdAt);
    }

    public StockMovementId getId() {
        return id;
    }

    public StockId getStockId() {
        return stockId;
    }

    public StockMovementType getMovementType() {
        return movementType;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getQuantityOnHandBefore() {
        return quantityOnHandBefore;
    }

    public int getQuantityOnHandAfter() {
        return quantityOnHandAfter;
    }

    public int getQuantityReservedBefore() {
        return quantityReservedBefore;
    }

    public int getQuantityReservedAfter() {
        return quantityReservedAfter;
    }

    public String getReason() {
        return reason;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public UUID getPerformedBy() {
        return performedBy;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
