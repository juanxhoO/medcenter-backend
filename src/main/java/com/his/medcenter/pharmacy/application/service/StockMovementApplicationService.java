package com.his.medcenter.pharmacy.application.service;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.pharmacy.application.dto.CreateStockMovementCommand;
import com.his.medcenter.pharmacy.application.dto.StockMovementResponseDto;
import com.his.medcenter.pharmacy.application.port.in.CreateStockMovementUseCase;
import com.his.medcenter.pharmacy.application.port.in.GetStockMovementUseCase;
import com.his.medcenter.pharmacy.domain.exception.StockMovementNotFoundException;
import com.his.medcenter.pharmacy.domain.exception.StockNotFoundException;
import com.his.medcenter.pharmacy.domain.model.StockId;
import com.his.medcenter.pharmacy.domain.model.StockMovement;
import com.his.medcenter.pharmacy.domain.model.StockMovementFilter;
import com.his.medcenter.pharmacy.domain.model.StockMovementId;
import com.his.medcenter.pharmacy.domain.repository.StockMovementRepository;
import com.his.medcenter.pharmacy.domain.repository.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * Application service orchestrating stock movement audit log use cases.
 */
@Service
@Transactional
public class StockMovementApplicationService implements
        CreateStockMovementUseCase,
        GetStockMovementUseCase {

    private final StockMovementRepository stockMovementRepository;
    private final StockRepository stockRepository;

    public StockMovementApplicationService(
            StockMovementRepository stockMovementRepository,
            StockRepository stockRepository
    ) {
        this.stockMovementRepository = Objects.requireNonNull(
                stockMovementRepository,
                "StockMovementRepository cannot be null");
        this.stockRepository = Objects.requireNonNull(
                stockRepository,
                "StockRepository cannot be null");
    }

    @Override
    public StockMovementResponseDto createStockMovement(CreateStockMovementCommand command) {
        Objects.requireNonNull(command, "CreateStockMovementCommand cannot be null");

        StockId stockId = StockId.of(command.stockId());
        if (!stockRepository.existsById(stockId)) {
            throw new StockNotFoundException(stockId);
        }

        StockMovement movement = StockMovement.create(
                stockId,
                command.movementType(),
                command.quantity(),
                command.quantityOnHandBefore(),
                command.quantityOnHandAfter(),
                command.quantityReservedBefore(),
                command.quantityReservedAfter(),
                command.reason(),
                command.referenceId(),
                command.referenceType(),
                command.performedBy(),
                command.notes()
        );

        StockMovement saved = stockMovementRepository.save(movement);
        return StockMovementResponseDto.fromDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public StockMovementResponseDto getStockMovementById(StockMovementId id) {
        Objects.requireNonNull(id, "StockMovementId cannot be null");
        return stockMovementRepository.findById(id)
                .map(StockMovementResponseDto::fromDomain)
                .orElseThrow(() -> new StockMovementNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public InfinityPaginationResponse<StockMovementResponseDto> getStockMovements(
            StockMovementFilter filter,
            PaginationQuery pagination
    ) {
        StockMovementFilter effectiveFilter = filter != null
                ? filter
                : StockMovementFilter.empty();
        PaginationQuery effectivePagination = pagination != null
                ? pagination
                : PaginationQuery.of(null, null, null, null);

        PagedResult<StockMovement> result = stockMovementRepository.findAll(
                effectiveFilter,
                effectivePagination
        );

        return InfinityPaginationResponse.from(
                result,
                effectivePagination,
                StockMovementResponseDto::fromDomain
        );
    }
}
