package com.his.medcenter.pharmacy.infrastructure.persistence.entity;

import com.his.medcenter.pharmacy.domain.model.StockMovementType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "stock_movement", indexes = {
                @Index(name = "idx_stock_movement_stock", columnList = "stock_id"),
                @Index(name = "idx_stock_movement_type", columnList = "movement_type"),
                @Index(name = "idx_stock_movement_created_at", columnList = "created_at"),
                @Index(name = "idx_stock_movement_performed_by", columnList = "performed_by"),
                @Index(name = "idx_stock_movement_reference", columnList = "reference_type, reference_id")
})
public class StockMovementJpaEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "id", nullable = false, updatable = false)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "stock_id", nullable = false, updatable = false)
        private StockJpaEntity stock;

        @Enumerated(EnumType.STRING)
        @Column(name = "movement_type", nullable = false, length = 50, updatable = false)
        private StockMovementType movementType;

        @Column(name = "quantity", nullable = false, updatable = false)
        private Integer quantity;

        @Column(name = "quantity_before", nullable = false, updatable = false)
        private Integer quantityBefore;

        @Column(name = "quantity_after", nullable = false, updatable = false)
        private Integer quantityAfter;

        @Column(name = "reserved_before", nullable = false, updatable = false)
        private Integer reservedBefore;

        @Column(name = "reserved_after", nullable = false, updatable = false)
        private Integer reservedAfter;

        @Column(name = "reason", length = 255, updatable = false)
        private String reason;

        @Column(name = "reference_id", length = 100, updatable = false)
        private String referenceId;

        @Column(name = "reference_type", length = 50, updatable = false)
        private String referenceType;

        @Column(name = "performed_by", length = 100, updatable = false)
        private String performedBy;

        @Column(name = "notes", columnDefinition = "TEXT", updatable = false)
        private String notes;

        @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;

        public StockMovementJpaEntity() {
        }

        public StockMovementJpaEntity(
                        Long id,
                        StockJpaEntity stock,
                        StockMovementType movementType,
                        Integer quantity,
                        Integer quantityBefore,
                        Integer quantityAfter,
                        Integer reservedBefore,
                        Integer reservedAfter,
                        String reason,
                        String referenceId,
                        String referenceType,
                        String performedBy,
                        String notes,
                        LocalDateTime createdAt) {
                this.id = id;
                this.stock = stock;
                this.movementType = movementType;
                this.quantity = quantity;
                this.quantityBefore = quantityBefore;
                this.quantityAfter = quantityAfter;
                this.reservedBefore = reservedBefore;
                this.reservedAfter = reservedAfter;
                this.reason = reason;
                this.referenceId = referenceId;
                this.referenceType = referenceType;
                this.performedBy = performedBy;
                this.notes = notes;
                this.createdAt = createdAt;
        }

        @PrePersist
        protected void onCreate() {
                if (createdAt == null) {
                        createdAt = LocalDateTime.now();
                }
        }

        // Getters

        public Long getId() {
                return id;
        }

        public StockJpaEntity getStock() {
                return stock;
        }

        public StockMovementType getMovementType() {
                return movementType;
        }

        public Integer getQuantity() {
                return quantity;
        }

        public Integer getQuantityBefore() {
                return quantityBefore;
        }

        public Integer getQuantityAfter() {
                return quantityAfter;
        }

        public Integer getReservedBefore() {
                return reservedBefore;
        }

        public Integer getReservedAfter() {
                return reservedAfter;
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

        public String getPerformedBy() {
                return performedBy;
        }

        public String getNotes() {
                return notes;
        }

        public LocalDateTime getCreatedAt() {
                return createdAt;
        }
}