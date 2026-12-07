package com.his.medcenter.pharmacy.infrastructure.rest;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.pharmacy.application.dto.StockResponseDto;
import com.his.medcenter.pharmacy.application.port.in.CreateStockUseCase;
import com.his.medcenter.pharmacy.application.port.in.GetStockUseCase;
import com.his.medcenter.pharmacy.application.service.StockApplicationService;
import com.his.medcenter.pharmacy.domain.model.StockId;
import com.his.medcenter.pharmacy.infrastructure.rest.dto.CreateStockRequest;
import com.his.medcenter.pharmacy.infrastructure.rest.dto.StockQuantityRequest;
import com.his.medcenter.pharmacy.infrastructure.rest.dto.StockQueryRequest;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/pharmacy/stocks")
public class StockController {

    private final CreateStockUseCase createStockUseCase;
    private final GetStockUseCase getStockUseCase;
    private final StockApplicationService stockApplicationService;

    public StockController(
            CreateStockUseCase createStockUseCase,
            GetStockUseCase getStockUseCase,
            StockApplicationService stockApplicationService
    ) {
        this.createStockUseCase = createStockUseCase;
        this.getStockUseCase = getStockUseCase;
        this.stockApplicationService = stockApplicationService;
    }

    // ── Commands ─────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<StockResponseDto> createStock(
            @Valid @RequestBody CreateStockRequest request
    ) {
        StockResponseDto created = createStockUseCase.createStock(request.toCommand());
        URI location = URI.create("/api/v1/pharmacy/stocks/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    // ── Inventory operations ─────────────────────────────────────────────

    @PostMapping("/{id}/receive")
    public ResponseEntity<StockResponseDto> receiveStock(
            @PathVariable Long id,
            @Valid @RequestBody StockQuantityRequest request
    ) {
        return ResponseEntity.ok(
                stockApplicationService.receiveStock(StockId.of(id), request.quantity())
        );
    }

    @PostMapping("/{id}/reserve")
    public ResponseEntity<StockResponseDto> reserveStock(
            @PathVariable Long id,
            @Valid @RequestBody StockQuantityRequest request
    ) {
        return ResponseEntity.ok(
                stockApplicationService.reserveStock(StockId.of(id), request.quantity())
        );
    }

    @PostMapping("/{id}/release")
    public ResponseEntity<StockResponseDto> releaseStock(
            @PathVariable Long id,
            @Valid @RequestBody StockQuantityRequest request
    ) {
        return ResponseEntity.ok(
                stockApplicationService.releaseStock(StockId.of(id), request.quantity())
        );
    }

    @PostMapping("/{id}/dispense")
    public ResponseEntity<StockResponseDto> dispenseStock(
            @PathVariable Long id,
            @Valid @RequestBody StockQuantityRequest request
    ) {
        return ResponseEntity.ok(
                stockApplicationService.dispenseStock(StockId.of(id), request.quantity())
        );
    }

    @PostMapping("/{id}/adjust")
    public ResponseEntity<StockResponseDto> adjustStock(
            @PathVariable Long id,
            @Valid @RequestBody StockQuantityRequest request
    ) {
        return ResponseEntity.ok(
                stockApplicationService.adjustStock(StockId.of(id), request.quantity(), request.reason())
        );
    }

    // ── Filtered and paginated lookup ────────────────────────────────────

    @GetMapping
    public ResponseEntity<InfinityPaginationResponse<StockResponseDto>> getStocks(
            @ParameterObject @ModelAttribute StockQueryRequest query
    ) {
        InfinityPaginationResponse<StockResponseDto> response =
                getStockUseCase.getStock(query.toFilter(), query.toPagination());
        return ResponseEntity.ok(response);
    }

    // ── Single-entity lookups ────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<StockResponseDto> getStockById(@PathVariable Long id) {
        StockResponseDto stock = getStockUseCase.getStockById(StockId.of(id));
        return ResponseEntity.ok(stock);
    }
}
