package com.his.medcenter.pharmacy.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * JPA Entity representing one medication line within a {@link DispensationJpaEntity}.
 */
@Entity
@Table(name = "dispensation_items", indexes = {
        @Index(name = "idx_dispensation_items_dispensation", columnList = "dispensation_id"),
        @Index(name = "idx_dispensation_items_medication", columnList = "medication_id"),
        @Index(name = "idx_dispensation_items_stock", columnList = "stock_id")
})
public class DispensationItemJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dispensation_id", nullable = false, updatable = false)
    private DispensationJpaEntity dispensation;

    @Column(name = "prescription_item_id")
    private Long prescriptionItemId;

    @Column(name = "medication_id", nullable = false)
    private Long medicationId;

    @Column(name = "stock_id", nullable = false)
    private Long stockId;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "unit_price_at_dispense", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPriceAtDispense;

    @Column(name = "dosage_instruction", length = 500)
    private String dosageInstruction;

    public DispensationItemJpaEntity() {
    }

    public DispensationItemJpaEntity(
            UUID id,
            Long prescriptionItemId,
            Long medicationId,
            Long stockId,
            int quantity,
            BigDecimal unitPriceAtDispense,
            String dosageInstruction
    ) {
        this.id = id;
        this.prescriptionItemId = prescriptionItemId;
        this.medicationId = medicationId;
        this.stockId = stockId;
        this.quantity = quantity;
        this.unitPriceAtDispense = unitPriceAtDispense;
        this.dosageInstruction = dosageInstruction;
    }

    // Getters and Setters

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public DispensationJpaEntity getDispensation() { return dispensation; }
    public void setDispensation(DispensationJpaEntity dispensation) { this.dispensation = dispensation; }

    public Long getPrescriptionItemId() { return prescriptionItemId; }
    public void setPrescriptionItemId(Long prescriptionItemId) { this.prescriptionItemId = prescriptionItemId; }

    public Long getMedicationId() { return medicationId; }
    public void setMedicationId(Long medicationId) { this.medicationId = medicationId; }

    public Long getStockId() { return stockId; }
    public void setStockId(Long stockId) { this.stockId = stockId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPriceAtDispense() { return unitPriceAtDispense; }
    public void setUnitPriceAtDispense(BigDecimal unitPriceAtDispense) { this.unitPriceAtDispense = unitPriceAtDispense; }

    public String getDosageInstruction() { return dosageInstruction; }
    public void setDosageInstruction(String dosageInstruction) { this.dosageInstruction = dosageInstruction; }
}
