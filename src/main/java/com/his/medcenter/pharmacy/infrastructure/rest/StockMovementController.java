package com.his.medcenter.pharmacy.infrastructure.rest;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.pharmacy.application.dto.StockMovementResponseDto;
import com.his.medcenter.pharmacy.application.port.in.CreateStockMovementUseCase;
import com.his.medcenter.pharmacy.application.port.in.GetStockMovementUseCase;
import com.his.medcenter.pharmacy.domain.model.StockMovementId;
import com.his.medcenter.pharmacy.infrastructure.rest.dto.CreateStockMovementRequest;
import com.his.medcenter.pharmacy.infrastructure.rest.dto.StockMovementQueryRequest;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/pharmacy/stock-movements")
public class StockMovementController {

    private final CreateStockMovementUseCase createStockMovementUseCase;
    private final GetStockMovementUseCase getStockMovementUseCase;

    public StockMovementController(
            CreateStockMovementUseCase createStockMovementUseCase,
            GetStockMovementUseCase getStockMovementUseCase
    ) {
        this.createStockMovementUseCase = createStockMovementUseCase;
        this.getStockMovementUseCase = getStockMovementUseCase;
    }

    @PostMapping
    public ResponseEntity<StockMovementResponseDto> createStockMovement(
            @Valid @RequestBody CreateStockMovementRequest request
    ) {
        StockMovementResponseDto created =
                createStockMovementUseCase.createStockMovement(request.toCommand());
        URI location = URI.create("/api/v1/pharmacy/stock-movements/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<InfinityPaginationResponse<StockMovementResponseDto>> getStockMovements(
            @ParameterObject @ModelAttribute StockMovementQueryRequest query
    ) {
        InfinityPaginationResponse<StockMovementResponseDto> response =
                getStockMovementUseCase.getStockMovements(query.toFilter(), query.toPagination());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StockMovementResponseDto> getStockMovementById(@PathVariable Long id) {
        StockMovementResponseDto movement =
                getStockMovementUseCase.getStockMovementById(StockMovementId.of(id));
        return ResponseEntity.ok(movement);
    }
}
