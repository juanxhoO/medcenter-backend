package com.his.medcenter.pharmacy.domain.model;

import com.his.medcenter.pharmacy.domain.exception.InvalidDispensationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Aggregate Root representing the delivery of medications to a patient.
 *
 * <p>
 * A dispensation records the actual medications delivered by the pharmacy,
 * independently of the prescription that may have originated the request.
 * </p>
 *
 * <p>
 * A dispensation can be associated with a prescription or created without
 * one, for example in emergency or inpatient scenarios.
 * </p>
 *
 * <p>
 * One dispensation can contain multiple DispensationItems.
 * </p>
 *
 * <p>
 * Financial responsibility is tracked independently from inventory:
 * medication can be paid by the patient, covered by insurance, provided
 * by the hospital, or supplied through other programs.
 * </p>
 */
public class Dispensation {

    private final DispensationId id;

    private final Long prescriptionId;

    private final Long patientId;

    private final Long dispensedByStaffId;

    private final DispensationType dispensationType;

    private final List<DispensationItem> items;

    private DispensationStatus status;

    private final BigDecimal totalAmount;

    private final BigDecimal patientAmount;

    private final BigDecimal coveredAmount;

    private final LocalDateTime dispensedAt;

    private final LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String notes;

    private Dispensation(
            DispensationId id,
            Long prescriptionId,
            Long patientId,
            Long dispensedByStaffId,
            DispensationType dispensationType,
            List<DispensationItem> items,
            DispensationStatus status,
            BigDecimal totalAmount,
            BigDecimal patientAmount,
            BigDecimal coveredAmount,
            LocalDateTime dispensedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            String notes) {
        this.id = id;

        this.prescriptionId = prescriptionId;

        this.patientId = Objects.requireNonNull(
                patientId,
                "Patient ID cannot be null");

        this.dispensedByStaffId = Objects.requireNonNull(
                dispensedByStaffId,
                "Staff ID cannot be null");

        this.dispensationType = Objects.requireNonNull(
                dispensationType,
                "Dispensation type cannot be null");

        if (items == null || items.isEmpty()) {
            throw new InvalidDispensationException(
                    "Dispensation must contain at least one item");
        }

        this.items = new ArrayList<>(items);

        this.status = Objects.requireNonNull(
                status,
                "Dispensation status cannot be null");

        this.totalAmount = validateAmount(
                totalAmount,
                "Total amount cannot be negative");

        this.patientAmount = validateAmount(
                patientAmount,
                "Patient amount cannot be negative");

        this.coveredAmount = validateAmount(
                coveredAmount,
                "Covered amount cannot be negative");

        this.dispensedAt = Objects.requireNonNull(
                dispensedAt,
                "Dispensed timestamp cannot be null");

        this.createdAt = Objects.requireNonNull(
                createdAt,
                "Created timestamp cannot be null");

        this.updatedAt = Objects.requireNonNull(
                updatedAt,
                "Updated timestamp cannot be null");

        this.notes = notes;

        validateFinancialAmounts();
    }

    // ── Factory Methods ──────────────────────────────────────────────

    /**
     * Creates a new dispensation.
     *
     * @param prescriptionId     optional prescription reference
     * @param patientId          patient receiving medication
     * @param dispensedByStaffId pharmacist or authorized staff
     * @param dispensationType   financial coverage type
     * @param items              medications actually delivered
     * @param patientAmount      amount paid by patient
     * @param coveredAmount      amount covered by another entity
     * @param notes              additional information
     */
    public static Dispensation create(
            Long prescriptionId,
            Long patientId,
            Long dispensedByStaffId,
            DispensationType dispensationType,
            List<DispensationItem> items,
            BigDecimal patientAmount,
            BigDecimal coveredAmount,
            String notes) {
        LocalDateTime now = LocalDateTime.now();

        BigDecimal totalAmount = items == null
                ? BigDecimal.ZERO
                : items.stream()
                        .map(DispensationItem::getSubtotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new Dispensation(
                null,
                prescriptionId,
                patientId,
                dispensedByStaffId,
                dispensationType,
                items,
                DispensationStatus.COMPLETED,
                totalAmount,
                patientAmount,
                coveredAmount,
                now,
                now,
                now,
                notes);
    }

    /**
     * Reconstitutes an existing dispensation from persistence.
     */
    public static Dispensation reconstitute(
            DispensationId id,
            Long prescriptionId,
            Long patientId,
            Long dispensedByStaffId,
            DispensationType dispensationType,
            List<DispensationItem> items,
            DispensationStatus status,
            BigDecimal totalAmount,
            BigDecimal patientAmount,
            BigDecimal coveredAmount,
            LocalDateTime dispensedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            String notes) {
        Objects.requireNonNull(
                id,
                "Dispensation ID cannot be null");

        return new Dispensation(
                id,
                prescriptionId,
                patientId,
                dispensedByStaffId,
                dispensationType,
                items,
                status,
                totalAmount,
                patientAmount,
                coveredAmount,
                dispensedAt,
                createdAt,
                updatedAt,
                notes);
    }

    // ── Business Methods ─────────────────────────────────────────────

    /**
     * Reverses a dispensation.
     *
     * <p>
     * Inventory restoration must be coordinated by the application
     * service and must only occur when the medication can safely be
     * returned to usable stock.
     * </p>
     */
    public void reverse(String reason) {

        if (this.status == DispensationStatus.REVERSED) {
            throw new InvalidDispensationException(
                    "Dispensation has already been reversed");
        }

        if (reason == null || reason.trim().isEmpty()) {
            throw new InvalidDispensationException(
                    "Reversal reason cannot be blank");
        }

        this.status = DispensationStatus.REVERSED;

        this.notes = reason.trim();

        touch();
    }

    /**
     * Calculates the total amount paid and covered.
     */
    public BigDecimal getSettledAmount() {
        return patientAmount.add(coveredAmount);
    }

    /**
     * Checks whether medication was provided without patient payment.
     */
    public boolean isFreeForPatient() {
        return patientAmount.compareTo(BigDecimal.ZERO) == 0;
    }

    /**
     * Updates additional notes.
     */
    public void updateNotes(String notes) {
        this.notes = notes != null && !notes.isBlank()
                ? notes.trim()
                : null;

        touch();
    }

    // ── Validation Helpers ──────────────────────────────────────────

    private void validateFinancialAmounts() {

        if (patientAmount.add(coveredAmount)
                .compareTo(totalAmount) != 0) {

            throw new InvalidDispensationException(
                    "Patient amount plus covered amount must equal total amount");
        }
    }

    private static BigDecimal validateAmount(
            BigDecimal amount,
            String message) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidDispensationException(message);
        }

        return amount;
    }

    private void touch() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── Getters ──────────────────────────────────────────────────────

    public DispensationId getId() {
        return id;
    }

    public Long getPrescriptionId() {
        return prescriptionId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Long getDispensedByStaffId() {
        return dispensedByStaffId;
    }

    public DispensationType getDispensationType() {
        return dispensationType;
    }

    public List<DispensationItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public DispensationStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getPatientAmount() {
        return patientAmount;
    }

    public BigDecimal getCoveredAmount() {
        return coveredAmount;
    }

    public LocalDateTime getDispensedAt() {
        return dispensedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public String getNotes() {
        return notes;
    }
}