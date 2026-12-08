package com.his.medcenter.pharmacy.domain.model;

import com.his.medcenter.pharmacy.domain.exception.InvalidDispensationException;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/**
 * Entity representing one medication line within a Dispensation.
 *
 * <p>
 * Each item records the medication actually delivered, the stock batch
 * from which it was taken, the quantity dispensed, and the unit price
 * at the time of dispensation.
 * </p>
 *
 * <p>
 * The prescription item reference is optional because medications
 * may also be dispensed without a conventional prescription.
 * </p>
 */
public class DispensationItem {

    private final UUID id;

    private final Long prescriptionItemId;

    private final MedicationId medicationId;

    private final StockId stockId;

    private final int quantity;

    private final BigDecimal unitPriceAtDispense;

    private final String dosageInstruction;

    private DispensationItem(
            UUID id,
            Long prescriptionItemId,
            MedicationId medicationId,
            StockId stockId,
            int quantity,
            BigDecimal unitPriceAtDispense,
            String dosageInstruction) {
        this.id = Objects.requireNonNull(
                id,
                "Dispensation item ID cannot be null");

        this.prescriptionItemId = prescriptionItemId;

        this.medicationId = Objects.requireNonNull(
                medicationId,
                "Medication ID cannot be null");

        this.stockId = Objects.requireNonNull(
                stockId,
                "Stock ID cannot be null");

        if (quantity <= 0) {
            throw new InvalidDispensationException(
                    "Dispensed quantity must be greater than zero");
        }

        this.quantity = quantity;

        this.unitPriceAtDispense = validateUnitPrice(
                unitPriceAtDispense);

        this.dosageInstruction = trimOrNull(dosageInstruction);
    }

    // ── Factory Methods ──────────────────────────────────────────────

    /**
     * Creates a new dispensation item.
     */
    public static DispensationItem create(
            Long prescriptionItemId,
            MedicationId medicationId,
            StockId stockId,
            int quantity,
            BigDecimal unitPriceAtDispense,
            String dosageInstruction) {
        return new DispensationItem(
                UUID.randomUUID(),
                prescriptionItemId,
                medicationId,
                stockId,
                quantity,
                unitPriceAtDispense,
                dosageInstruction);
    }

    /**
     * Reconstitutes an existing dispensation item from persistence.
     */
    public static DispensationItem reconstitute(
            UUID id,
            Long prescriptionItemId,
            MedicationId medicationId,
            StockId stockId,
            int quantity,
            BigDecimal unitPriceAtDispense,
            String dosageInstruction) {
        return new DispensationItem(
                id,
                prescriptionItemId,
                medicationId,
                stockId,
                quantity,
                unitPriceAtDispense,
                dosageInstruction);
    }

    // ── Query Methods ────────────────────────────────────────────────

    /**
     * Calculates the subtotal for this dispensation item.
     */
    public BigDecimal getSubtotal() {
        return unitPriceAtDispense.multiply(
                BigDecimal.valueOf(quantity));
    }

    // ── Validation Helpers ───────────────────────────────────────────

    private static BigDecimal validateUnitPrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidDispensationException(
                    "Unit price cannot be null or negative");
        }

        return price;
    }

    private static String trimOrNull(String value) {
        return value != null && !value.isBlank()
                ? value.trim()
                : null;
    }

    // ── Getters ──────────────────────────────────────────────────────

    public UUID getId() {
        return id;
    }

    public Long getPrescriptionItemId() {
        return prescriptionItemId;
    }

    public MedicationId getMedicationId() {
        return medicationId;
    }

    public StockId getStockId() {
        return stockId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPriceAtDispense() {
        return unitPriceAtDispense;
    }

    public String getDosageInstruction() {
        return dosageInstruction;
    }
}