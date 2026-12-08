package com.his.medcenter.pharmacy.infrastructure.persistence.entity;

import com.his.medcenter.pharmacy.domain.model.DispensationStatus;
import com.his.medcenter.pharmacy.domain.model.DispensationType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Entity representing the persistent database representation of a Dispensation.
 */
@Entity
@Table(name = "dispensations", indexes = {
        @Index(name = "idx_dispensations_patient", columnList = "patient_id"),
        @Index(name = "idx_dispensations_prescription", columnList = "prescription_id"),
        @Index(name = "idx_dispensations_staff", columnList = "dispensed_by_staff_id"),
        @Index(name = "idx_dispensations_status", columnList = "status"),
        @Index(name = "idx_dispensations_dispensed_at", columnList = "dispensed_at")
})
public class DispensationJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "prescription_id")
    private Long prescriptionId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "dispensed_by_staff_id", nullable = false)
    private Long dispensedByStaffId;

    @Enumerated(EnumType.STRING)
    @Column(name = "dispensation_type", nullable = false, length = 50)
    private DispensationType dispensationType;

    @OneToMany(mappedBy = "dispensation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DispensationItemJpaEntity> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private DispensationStatus status;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "patient_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal patientAmount;

    @Column(name = "covered_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal coveredAmount;

    @Column(name = "dispensed_at", nullable = false)
    private LocalDateTime dispensedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public DispensationJpaEntity() {
    }

    public DispensationJpaEntity(
            Long id,
            Long prescriptionId,
            Long patientId,
            Long dispensedByStaffId,
            DispensationType dispensationType,
            DispensationStatus status,
            BigDecimal totalAmount,
            BigDecimal patientAmount,
            BigDecimal coveredAmount,
            LocalDateTime dispensedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            String notes
    ) {
        this.id = id;
        this.prescriptionId = prescriptionId;
        this.patientId = patientId;
        this.dispensedByStaffId = dispensedByStaffId;
        this.dispensationType = dispensationType;
        this.status = status;
        this.totalAmount = totalAmount;
        this.patientAmount = patientAmount;
        this.coveredAmount = coveredAmount;
        this.dispensedAt = dispensedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.notes = notes;
    }

    public void addItem(DispensationItemJpaEntity item) {
        items.add(item);
        item.setDispensation(this);
    }

    // Getters and Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(Long prescriptionId) { this.prescriptionId = prescriptionId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getDispensedByStaffId() { return dispensedByStaffId; }
    public void setDispensedByStaffId(Long dispensedByStaffId) { this.dispensedByStaffId = dispensedByStaffId; }

    public DispensationType getDispensationType() { return dispensationType; }
    public void setDispensationType(DispensationType dispensationType) { this.dispensationType = dispensationType; }

    public List<DispensationItemJpaEntity> getItems() { return items; }
    public void setItems(List<DispensationItemJpaEntity> items) { this.items = items; }

    public DispensationStatus getStatus() { return status; }
    public void setStatus(DispensationStatus status) { this.status = status; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public BigDecimal getPatientAmount() { return patientAmount; }
    public void setPatientAmount(BigDecimal patientAmount) { this.patientAmount = patientAmount; }

    public BigDecimal getCoveredAmount() { return coveredAmount; }
    public void setCoveredAmount(BigDecimal coveredAmount) { this.coveredAmount = coveredAmount; }

    public LocalDateTime getDispensedAt() { return dispensedAt; }
    public void setDispensedAt(LocalDateTime dispensedAt) { this.dispensedAt = dispensedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
