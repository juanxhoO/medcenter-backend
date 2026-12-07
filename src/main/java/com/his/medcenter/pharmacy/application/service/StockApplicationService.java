package com.his.medcenter.pharmacy.application.service;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.pharmacy.application.dto.CreateStockCommand;
import com.his.medcenter.pharmacy.application.dto.StockResponseDto;
import com.his.medcenter.pharmacy.application.port.in.CreateStockUseCase;
import com.his.medcenter.pharmacy.application.port.in.GetStockUseCase;
import com.his.medcenter.pharmacy.domain.exception.MedicationNotFoundException;
import com.his.medcenter.pharmacy.domain.exception.StockAlreadyExistsException;
import com.his.medcenter.pharmacy.domain.exception.StockNotFoundException;
import com.his.medcenter.pharmacy.domain.model.MedicationId;
import com.his.medcenter.pharmacy.domain.model.Stock;
import com.his.medcenter.pharmacy.domain.model.StockFilter;
import com.his.medcenter.pharmacy.domain.model.StockId;
import com.his.medcenter.pharmacy.domain.repository.MedicationRepository;
import com.his.medcenter.pharmacy.domain.repository.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class StockApplicationService implements
                CreateStockUseCase,
                GetStockUseCase {

        private final StockRepository stockRepository;
        private final MedicationRepository medicationRepository;

        public StockApplicationService(
                        StockRepository stockRepository,
                        MedicationRepository medicationRepository) {
                this.stockRepository = Objects.requireNonNull(
                                stockRepository,
                                "StockRepository cannot be null");
                this.medicationRepository = Objects.requireNonNull(
                                medicationRepository,
                                "MedicationRepository cannot be null");
        }

        // ── Commands ─────────────────────────────────────────────────────────

        @Override
        public StockResponseDto createStock(CreateStockCommand command) {
                Objects.requireNonNull(command, "CreateStockCommand cannot be null");

                MedicationId medicationId = MedicationId.of(command.medicationId());

                medicationRepository.findById(medicationId)
                                .orElseThrow(() -> new MedicationNotFoundException(medicationId));

                if (stockRepository.existsByMedicationIdAndBatchNumber(
                                medicationId,
                                command.batchNumber())) {
                        throw new StockAlreadyExistsException(
                                        "Stock batch already exists for medication ID "
                                                        + command.medicationId()
                                                        + " with batch number: "
                                                        + command.batchNumber());
                }

                Stock stock = Stock.create(
                                medicationId,
                                command.batchNumber(),
                                command.quantityOnHand(),
                                command.minStockLevel(),
                                command.expiryDate(),
                                command.receivedDate(),
                                command.storageLocation());

                Stock saved = stockRepository.save(stock);

                return StockResponseDto.fromDomain(saved);
        }

        public StockResponseDto receiveStock(StockId id, int quantity) {
                Stock stock = findStockOrThrow(id);
                stock.receive(quantity);
                return StockResponseDto.fromDomain(stockRepository.save(stock));
        }

        public StockResponseDto reserveStock(StockId id, int quantity) {
                Stock stock = findStockOrThrow(id);
                stock.reserve(quantity);
                return StockResponseDto.fromDomain(stockRepository.save(stock));
        }

        public StockResponseDto releaseStock(StockId id, int quantity) {
                Stock stock = findStockOrThrow(id);
                stock.releaseReservation(quantity);
                return StockResponseDto.fromDomain(stockRepository.save(stock));
        }

        public StockResponseDto dispenseStock(StockId id, int quantity) {
                Stock stock = findStockOrThrow(id);
                stock.dispense(quantity);
                return StockResponseDto.fromDomain(stockRepository.save(stock));
        }

        public StockResponseDto adjustStock(StockId id, int newOnHandQuantity, String reason) {
                Stock stock = findStockOrThrow(id);
                stock.adjustTo(newOnHandQuantity, reason);
                return StockResponseDto.fromDomain(stockRepository.save(stock));
        }

        // ── Single-entity lookups ─────────────────────────────────────────────

        @Override
        @Transactional(readOnly = true)
        public StockResponseDto getStockById(StockId id) {
                return StockResponseDto.fromDomain(findStockOrThrow(id));
        }

        // ── Collection queries ────────────────────────────────────────────────

        @Override
        @Transactional(readOnly = true)
        public List<StockResponseDto> getAllStock() {
                return stockRepository.findAll().stream()
                                .map(StockResponseDto::fromDomain)
                                .toList();
        }

        @Override
        @Transactional(readOnly = true)
        public InfinityPaginationResponse<StockResponseDto> getStock(
                        StockFilter filter,
                        PaginationQuery pagination) {
                StockFilter effectiveFilter = filter != null
                                ? filter
                                : StockFilter.empty();

                PaginationQuery effectivePagination = pagination != null
                                ? pagination
                                : PaginationQuery.of(null, null, null, null);

                PagedResult<Stock> result = stockRepository.findAll(
                                effectiveFilter,
                                effectivePagination);

                return InfinityPaginationResponse.from(
                                result,
                                effectivePagination,
                                StockResponseDto::fromDomain);
        }

        // ── Medication queries ───────────────────────────────────────────────

        @Override
        @Transactional(readOnly = true)
        public List<StockResponseDto> getStockByMedicationId(Long medicationId) {
                Objects.requireNonNull(medicationId, "MedicationId cannot be null");

                return stockRepository.findByMedicationId(MedicationId.of(medicationId)).stream()
                                .map(StockResponseDto::fromDomain)
                                .toList();
        }

        // ── Inventory queries ────────────────────────────────────────────────

        @Override
        @Transactional(readOnly = true)
        public List<StockResponseDto> getAvailableStock() {
                LocalDate today = LocalDate.now();
                return stockRepository.findAll().stream()
                                .filter(stock -> stock.getAvailableQuantity() > 0 && !stock.isExpired(today))
                                .map(StockResponseDto::fromDomain)
                                .toList();
        }

        @Override
        @Transactional(readOnly = true)
        public List<StockResponseDto> getExpiringStock() {
                LocalDate threshold = LocalDate.now().plusDays(30);
                return stockRepository.findExpiringBatches(threshold).stream()
                                .map(StockResponseDto::fromDomain)
                                .toList();
        }

        // ── Internal helpers ─────────────────────────────────────────────────

        private Stock findStockOrThrow(StockId id) {
                Objects.requireNonNull(id, "StockId cannot be null");

                return stockRepository.findById(id)
                                .orElseThrow(() -> new StockNotFoundException(id));
        }
}