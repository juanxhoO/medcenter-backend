package com.his.medcenter.pharmacy.domain.model;

import com.his.medcenter.pharmacy.domain.exception.InvalidMedicationDataException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Aggregate Root representing a medication in the hospital pharmacy catalog.
 *
 * <p>Stores medication identification, pharmaceutical characteristics,
 * pricing, and inventory-related classification.</p>
 *
 * <p>Supports activation/deactivation and updating medication information
 * while preserving creation metadata.</p>
 */
public class Medication {

    private final MedicationId id;

    private String code;
    private String name;
    private String genericName;
    private String dosageForm;
    private String strength;
    private String unit;
    private BigDecimal unitPrice;
    private boolean controlled;
    private boolean active;

    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Medication(
            MedicationId id,
            String code,
            String name,
            String genericName,
            String dosageForm,
            String strength,
            String unit,
            BigDecimal unitPrice,
            boolean controlled,
            boolean active,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.code = validateNotBlank(code, "Medication code cannot be blank");
        this.name = validateNotBlank(name, "Medication name cannot be blank");
        this.genericName = trimOrNull(genericName);
        this.dosageForm = trimOrNull(dosageForm);
        this.strength = trimOrNull(strength);
        this.unit = trimOrNull(unit);
        this.unitPrice = validatePrice(unitPrice);
        this.controlled = controlled;
        this.active = active;
        this.createdAt = Objects.requireNonNull(
                createdAt, "Created timestamp cannot be null"
        );
        this.updatedAt = Objects.requireNonNull(
                updatedAt, "Updated timestamp cannot be null"
        );
    }

    // ── Factory Methods ──────────────────────────────────────────────

    /**
     * Creates a new medication.
     */
    public static Medication create(
            String code,
            String name,
            String genericName,
            String dosageForm,
            String strength,
            String unit,
            BigDecimal unitPrice,
            boolean controlled
    ) {
        LocalDateTime now = LocalDateTime.now();

        return new Medication(
                null,
                code,
                name,
                genericName,
                dosageForm,
                strength,
                unit,
                unitPrice,
                controlled,
                true,
                now,
                now
        );
    }

    /**
     * Reconstitutes an existing Medication aggregate from persistence.
     */
    public static Medication reconstitute(
            MedicationId id,
            String code,
            String name,
            String genericName,
            String dosageForm,
            String strength,
            String unit,
            BigDecimal unitPrice,
            boolean controlled,
            boolean active,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        Objects.requireNonNull(id, "Medication ID cannot be null");


        return new Medication(
                id,
                code,
                name,
                genericName,
                dosageForm,
                strength,
                unit,
                unitPrice,
                controlled,
                active,
                createdAt,
                updatedAt
        );
    }

    // ── Business Methods ─────────────────────────────────────────────

    /**
     * Updates medication information.
     */
    public void updateDetails(
            String code,
            String name,
            String genericName,
            String dosageForm,
            String strength,
            String unit,
            BigDecimal unitPrice,
            boolean controlled
    ) {
        this.name = validateNotBlank(name, "Medication name cannot be blank");
        this.genericName = trimOrNull(genericName);
        this.dosageForm = trimOrNull(dosageForm);
        this.strength = trimOrNull(strength);
        this.unit = trimOrNull(unit);
        this.unitPrice = validatePrice(unitPrice);
        this.controlled = controlled;

        touch();
    }

    /**
     * Changes the medication code.
     */
    public void changeCode(String code) {
        this.code = validateNotBlank(
                code, "Medication code cannot be blank"
        );

        touch();
    }

    /**
     * Updates the medication unit price.
     */
    public void updatePrice(BigDecimal unitPrice) {
        this.unitPrice = validatePrice(unitPrice);
        touch();
    }

    /**
     * Activates the medication.
     */
    public void activate() {
        if (active) {
            return;
        }

        this.active = true;
        touch();
    }

    /**
     * Deactivates the medication.
     */
    public void deactivate() {
        if (!active) {
            return;
        }

        this.active = false;
        touch();
    }

    /**
     * Updates the last modification timestamp.
     */
    private void touch() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── Validation ───────────────────────────────────────────────────

    private static String validateNotBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidMedicationDataException(message);
        }

        return value.trim();
    }

    private static BigDecimal validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidMedicationDataException(
                    "Unit price must be greater than or equal to zero"
            );
        }

        return price;
    }

    private static String trimOrNull(String value) {
        return value != null ? value.trim() : null;
    }

    // ── Getters ──────────────────────────────────────────────────────

    public MedicationId getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getGenericName() {
        return genericName;
    }

    public String getDosageForm() {
        return dosageForm;
    }

    public String getStrength() {
        return strength;
    }

    public String getUnit() {
        return unit;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public boolean isControlled() {
        return controlled;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}