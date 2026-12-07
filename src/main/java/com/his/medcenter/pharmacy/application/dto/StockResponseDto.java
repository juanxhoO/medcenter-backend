package com.his.medcenter.pharmacy.application.dto;

import com.his.medcenter.pharmacy.domain.model.Stock;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record StockResponseDto(
        Long id,
        Long medicationId,
        String batchNumber,
        Integer quantityOnHand,
        Integer quantityReserved,
        Integer availableQuantity,
        Integer minStockLevel,
        boolean lowStock,
        LocalDate expiryDate,
        LocalDate receivedDate,
        String storageLocation,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static StockResponseDto fromDomain(Stock stock) {
        return new StockResponseDto(
                stock.getId().value(),
                stock.getMedicationId().value(),
                stock.getBatchNumber(),
                stock.getQuantityOnHand(),
                stock.getQuantityReserved(),
                stock.getAvailableQuantity(),
                stock.getMinStockLevel(),
                stock.isLowStock(),
                stock.getExpiryDate(),
                stock.getReceivedDate(),
                stock.getStorageLocation(),
                stock.getCreatedAt(),
                stock.getUpdatedAt());
    }
}