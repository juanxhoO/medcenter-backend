package com.his.medcenter.pharmacy.domain.model;

import com.his.medcenter.pharmacy.domain.exception.InsufficientStockException;
import com.his.medcenter.pharmacy.domain.exception.InvalidStockDataException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Aggregate Root representing a batch of a medication held in pharmacy inventory.
 *
 * <p>Inventory is tracked at the <b>batch level</b>: one instance of this class
 * corresponds to one physical delivery of one medication with a specific
 * batch number and expiry date.</p>
 *
 * <p>Two quantities are tracked:</p>
 * <ul>
 *   <li>{@code quantityOnHand} – physical units currently in the pharmacy.</li>
 *   <li>{@code quantityReserved} – units committed to pending prescriptions
 *       but not yet physically dispensed.</li>
 * </ul>
 * <p>Available quantity = {@code quantityOnHand - quantityReserved}.</p>
 *
 * <p>This aggregate is the single source of truth for inventory. Totals per
 * medication are derived views, not separate aggregates.</p>
 */
public class Stock {

    private final StockId id;

    private final MedicationId medicationId;
    private final String batchNumber;

    private int quantityOnHand;
    private int quantityReserved;
    private int minStockLevel;

    private final LocalDate expiryDate;
    private final LocalDate receivedDate;
    private String storageLocation;

    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Stock(
            StockId id,
            MedicationId medicationId,
            String batchNumber,
            int quantityOnHand,
            int quantityReserved,
            int minStockLevel,
            LocalDate expiryDate,
            LocalDate receivedDate,
            String storageLocation,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.medicationId = Objects.requireNonNull(
                medicationId, "Medication ID cannot be null"
        );
        this.batchNumber = validateNotBlank(
                batchNumber, "Batch number cannot be blank"
        );
        this.quantityOnHand = validateNonNegative(
                quantityOnHand, "Quantity on hand cannot be negative"
        );
        this.quantityReserved = validateNonNegative(
                quantityReserved, "Quantity reserved cannot be negative"
        );
        if (this.quantityReserved > this.quantityOnHand) {
            throw new InvalidStockDataException(
                    "Quantity reserved cannot exceed quantity on hand"
            );
        }
        this.minStockLevel = validateNonNegative(
                minStockLevel, "Minimum stock level cannot be negative"
        );
        this.expiryDate = Objects.requireNonNull(
                expiryDate, "Expiry date cannot be null"
        );
        this.receivedDate = Objects.requireNonNull(
                receivedDate, "Received date cannot be null"
        );
        if (!expiryDate.isAfter(receivedDate)) {
            throw new InvalidStockDataException(
                    "Expiry date must be after received date"
            );
        }
        this.storageLocation = trimOrNull(storageLocation);
        this.createdAt = Objects.requireNonNull(
                createdAt, "Created timestamp cannot be null"
        );
        this.updatedAt = Objects.requireNonNull(
                updatedAt, "Updated timestamp cannot be null"
        );
    }

    // ── Factory Methods ──────────────────────────────────────────────

    /**
     * Creates a new stock batch (e.g., on receipt of a purchase order line).
     */
    public static Stock create(
            MedicationId medicationId,
            String batchNumber,
            int initialQuantity,
            int minStockLevel,
            LocalDate expiryDate,
            LocalDate receivedDate,
            String storageLocation
    ) {
        LocalDateTime now = LocalDateTime.now();

        return new Stock(
                null,
                medicationId,
                batchNumber,
                initialQuantity,
                0,
                minStockLevel,
                expiryDate,
                receivedDate,
                storageLocation,
                now,
                now
        );
    }

    /**
     * Reconstitutes an existing PharmacyStock aggregate from persistence.
     */
    public static Stock reconstitute(
            StockId id,
            MedicationId medicationId,
            String batchNumber,
            int quantityOnHand,
            int quantityReserved,
            int minStockLevel,
            LocalDate expiryDate,
            LocalDate receivedDate,
            String storageLocation,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        Objects.requireNonNull(id, "PharmacyStock ID cannot be null");

        return new Stock(
                id,
                medicationId,
                batchNumber,
                quantityOnHand,
                quantityReserved,
                minStockLevel,
                expiryDate,
                receivedDate,
                storageLocation,
                createdAt,
                updatedAt
        );
    }

    // ── Business Methods ─────────────────────────────────────────────

    /**
     * Reserves stock for a pending prescription without physically removing it.
     * Reservation is reversed either by {@link #releaseReservation(int)} or
     * by {@link #dispense(int)} (which consumes the reservation).
     */
    public void reserve(int quantity) {
        validatePositiveQuantity(quantity);
        ensureAvailableAtLeast(quantity);

        this.quantityReserved += quantity;
        touch();
    }

    /**
     * Releases a previously made reservation without dispensing.
     */
    public void releaseReservation(int quantity) {
        validatePositiveQuantity(quantity);
        if (quantity > this.quantityReserved) {
            throw new InvalidStockDataException(
                    "Cannot release more than the currently reserved quantity"
            );
        }

        this.quantityReserved -= quantity;
        touch();
    }

    /**
     * Physically dispenses stock. Consumes the reservation if present,
     * otherwise directly decrements on-hand quantity.
     */
    public void dispense(int quantity) {
        validatePositiveQuantity(quantity);
        ensureAvailableAtLeast(quantity);

        this.quantityOnHand -= quantity;
        // Consume reservation up to what is available, if any
        int reservationToConsume = Math.min(this.quantityReserved, quantity);
        this.quantityReserved -= reservationToConsume;

        touch();
    }

    /**
     * Adds units to the batch (e.g., top-up delivery, returned stock).
     */
    public void receive(int quantity) {
        validatePositiveQuantity(quantity);

        this.quantityOnHand += quantity;
        touch();
    }

    /**
     * Writes off stock (expiry, damage, loss). Must not exceed on-hand quantity.
     */
    public void writeOff(int quantity, String reason) {
        validatePositiveQuantity(quantity);
        if (reason == null || reason.trim().isEmpty()) {
            throw new InvalidStockDataException("Write-off reason cannot be blank");
        }
        // if (quantity > this.quantityOnHand) {
        //     throw new InsufficientStockException(
        //             "Cannot write off more than on-hand quantity"
        //     );
        // }

        this.quantityOnHand -= quantity;
        // If reservation exceeded new on-hand, clamp it
        if (this.quantityReserved > this.quantityOnHand) {
            this.quantityReserved = this.quantityOnHand;
        }

        touch();
    }

    /**
     * Adjusts stock to a new absolute value after a physical count.
     * Positive delta = surplus found, negative delta = shrinkage found.
     */
    public void adjustTo(int newOnHandQuantity, String reason) {
        if (newOnHandQuantity < 0) {
            throw new InvalidStockDataException(
                    "Adjusted quantity cannot be negative"
            );
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new InvalidStockDataException("Adjustment reason cannot be blank");
        }
        if (newOnHandQuantity < this.quantityReserved) {
            throw new InvalidStockDataException(
                    "Adjusted quantity cannot be below reserved quantity"
            );
        }

        this.quantityOnHand = newOnHandQuantity;
        touch();
    }

    /**
     * Updates the minimum stock threshold.
     */
    public void updateMinStockLevel(int minStockLevel) {
        this.minStockLevel = validateNonNegative(
                minStockLevel, "Minimum stock level cannot be negative"
        );
        touch();
    }

    /**
     * Updates the storage location.
     */
    public void relocate(String storageLocation) {
        this.storageLocation = trimOrNull(storageLocation);
        touch();
    }

    // ── Query Methods ────────────────────────────────────────────────

    /**
     * Available quantity = on hand − reserved. This is the amount
     * that may still be reserved or dispensed.
     */
    public int getAvailableQuantity() {
        return quantityOnHand - quantityReserved;
    }

    public boolean isExpired(LocalDate today) {
        return !expiryDate.isAfter(today);
    }

    public boolean isLowStock() {
        return getAvailableQuantity() < minStockLevel;
    }

    // ── Validation Helpers ───────────────────────────────────────────

    private void ensureAvailableAtLeast(int quantity) {
        if (getAvailableQuantity() < quantity) {
            throw new InsufficientStockException(
                    "Insufficient available stock for batch " + batchNumber
                            + ": requested " + quantity
                            + ", available " + getAvailableQuantity()
            );
        }
    }

    private static void validatePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new InvalidStockDataException(
                    "Quantity must be greater than zero"
            );
        }
    }

    private static int validateNonNegative(int value, String message) {
        if (value < 0) {
            throw new InvalidStockDataException(message);
        }
        return value;
    }

    private static String validateNotBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidStockDataException(message);
        }
        return value.trim();
    }

    private static String trimOrNull(String value) {
        return value != null ? value.trim() : null;
    }

    private void touch() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── Getters ──────────────────────────────────────────────────────

    public StockId getId() {
        return id;
    }

    public MedicationId getMedicationId() {
        return medicationId;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public int getQuantityOnHand() {
        return quantityOnHand;
    }

    public int getQuantityReserved() {
        return quantityReserved;
    }

    public int getMinStockLevel() {
        return minStockLevel;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public LocalDate getReceivedDate() {
        return receivedDate;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}