package com.his.medcenter.pharmacy.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * JPA Entity representing the persistent database representation of a Stock batch.
 */
@Entity
@Table(
        name = "stock",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_stock_med_batch",
                        columnNames = {"medication_id", "batch_number"}
                )
        },
        indexes = {
                @Index(name = "idx_stock_medication", columnList = "medication_id"),
                @Index(name = "idx_stock_expiry", columnList = "expiry_date"),
                @Index(name = "idx_stock_batch_number", columnList = "batch_number"),
                @Index(name = "idx_stock_available", columnList = "medication_id, expiry_date")
        }
)
public class StockJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medication_id", nullable = false)
    private MedicationJpaEntity medication;

    @Column(name = "batch_number", nullable = false, length = 100)
    private String batchNumber;

    @Column(name = "quantity_on_hand", nullable = false)
    private Integer quantityOnHand = 0;

    @Column(name = "quantity_reserved", nullable = false)
    private Integer quantityReserved = 0;

    @Column(name = "min_stock_level", nullable = false)
    private Integer minStockLevel = 0;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "received_date", nullable = false)
    private LocalDate receivedDate;

    @Column(name = "storage_location", length = 100)
    private String storageLocation;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public StockJpaEntity() {
    }

    public StockJpaEntity(
            Long id,
            MedicationJpaEntity medication,
            String batchNumber,
            Integer quantityOnHand,
            Integer quantityReserved,
            Integer minStockLevel,
            LocalDate expiryDate,
            LocalDate receivedDate,
            String storageLocation,
            Long version,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.medication = medication;
        this.batchNumber = batchNumber;
        this.quantityOnHand = quantityOnHand;
        this.quantityReserved = quantityReserved;
        this.minStockLevel = minStockLevel;
        this.expiryDate = expiryDate;
        this.receivedDate = receivedDate;
        this.storageLocation = storageLocation;
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MedicationJpaEntity getMedication() { return medication; }
    public void setMedication(MedicationJpaEntity medication) { this.medication = medication; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

    public Integer getQuantityOnHand() { return quantityOnHand; }
    public void setQuantityOnHand(Integer quantityOnHand) { this.quantityOnHand = quantityOnHand; }

    public Integer getQuantityReserved() { return quantityReserved; }
    public void setQuantityReserved(Integer quantityReserved) { this.quantityReserved = quantityReserved; }

    public Integer getMinStockLevel() { return minStockLevel; }
    public void setMinStockLevel(Integer minStockLevel) { this.minStockLevel = minStockLevel; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public LocalDate getReceivedDate() { return receivedDate; }
    public void setReceivedDate(LocalDate receivedDate) { this.receivedDate = receivedDate; }

    public String getStorageLocation() { return storageLocation; }
    public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Derived properties

    @Transient
    public Integer getAvailableQuantity() {
        return quantityOnHand - quantityReserved;
    }

    @Transient
    public boolean isLowStock() {
        return getAvailableQuantity() <= minStockLevel;
    }
}