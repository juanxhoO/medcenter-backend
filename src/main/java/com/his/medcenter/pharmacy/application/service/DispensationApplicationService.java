package com.his.medcenter.pharmacy.application.service;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.pharmacy.application.dto.*;
import com.his.medcenter.pharmacy.application.port.in.CreateDispensationUseCase;
import com.his.medcenter.pharmacy.application.port.in.GetDispensationUseCase;
import com.his.medcenter.pharmacy.application.port.in.ReverseDispensationUseCase;
import com.his.medcenter.pharmacy.domain.exception.DispensationNotFoundException;
import com.his.medcenter.pharmacy.domain.exception.InvalidDispensationException;
import com.his.medcenter.pharmacy.domain.exception.MedicationNotFoundException;
import com.his.medcenter.pharmacy.domain.exception.StockNotFoundException;
import com.his.medcenter.pharmacy.domain.model.*;
import com.his.medcenter.pharmacy.domain.repository.DispensationRepository;
import com.his.medcenter.pharmacy.domain.repository.MedicationRepository;
import com.his.medcenter.pharmacy.domain.repository.StockMovementRepository;
import com.his.medcenter.pharmacy.domain.repository.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Application service orchestrating medication dispensation use cases,
 * coordinating inventory deduction and movement audit records.
 */
@Service
@Transactional
public class DispensationApplicationService implements
        CreateDispensationUseCase,
        GetDispensationUseCase,
        ReverseDispensationUseCase {

    private final DispensationRepository dispensationRepository;
    private final StockRepository stockRepository;
    private final StockMovementRepository stockMovementRepository;
    private final MedicationRepository medicationRepository;

    public DispensationApplicationService(
            DispensationRepository dispensationRepository,
            StockRepository stockRepository,
            StockMovementRepository stockMovementRepository,
            MedicationRepository medicationRepository
    ) {
        this.dispensationRepository = Objects.requireNonNull(
                dispensationRepository,
                "DispensationRepository cannot be null");
        this.stockRepository = Objects.requireNonNull(
                stockRepository,
                "StockRepository cannot be null");
        this.stockMovementRepository = Objects.requireNonNull(
                stockMovementRepository,
                "StockMovementRepository cannot be null");
        this.medicationRepository = Objects.requireNonNull(
                medicationRepository,
                "MedicationRepository cannot be null");
    }

    @Override
    public DispensationResponseDto createDispensation(CreateDispensationCommand command) {
        Objects.requireNonNull(command, "CreateDispensationCommand cannot be null");

        if (command.items() == null || command.items().isEmpty()) {
            throw new InvalidDispensationException("Dispensation must contain at least one item");
        }

        List<DispensationItem> domainItems = new ArrayList<>();
        List<StockMovement> pendingMovements = new ArrayList<>();

        for (CreateDispensationItemCommand itemCmd : command.items()) {
            MedicationId medicationId = MedicationId.of(itemCmd.medicationId());
            Medication medication = medicationRepository.findById(medicationId)
                    .orElseThrow(() -> new MedicationNotFoundException(medicationId));

            StockId stockId = StockId.of(itemCmd.stockId());
            Stock stock = stockRepository.findByIdForUpdate(stockId)
                    .orElseThrow(() -> new StockNotFoundException(stockId));

            int onHandBefore = stock.getQuantityOnHand();
            int reservedBefore = stock.getQuantityReserved();

            stock.dispense(itemCmd.quantity());
            stockRepository.save(stock);

            BigDecimal unitPrice = itemCmd.unitPriceAtDispense() != null
                    ? itemCmd.unitPriceAtDispense()
                    : medication.getUnitPrice();

            domainItems.add(DispensationItem.create(
                    itemCmd.prescriptionItemId(),
                    medicationId,
                    stockId,
                    itemCmd.quantity(),
                    unitPrice,
                    itemCmd.dosageInstruction()
            ));

            pendingMovements.add(StockMovement.create(
                    stockId,
                    StockMovementType.DISPENSATION,
                    itemCmd.quantity(),
                    onHandBefore,
                    stock.getQuantityOnHand(),
                    reservedBefore,
                    stock.getQuantityReserved(),
                    "Medication dispensation",
                    command.prescriptionId() != null ? command.prescriptionId().toString() : null,
                    command.prescriptionId() != null ? "PRESCRIPTION" : "DISPENSATION",
                    null,
                    command.notes()
            ));
        }

        Dispensation dispensation = Dispensation.create(
                command.prescriptionId(),
                command.patientId(),
                command.dispensedByStaffId(),
                command.dispensationType(),
                domainItems,
                command.patientAmount(),
                command.coveredAmount(),
                command.notes()
        );

        Dispensation saved = dispensationRepository.save(dispensation);
        stockMovementRepository.saveAll(pendingMovements);

        return DispensationResponseDto.fromDomain(saved);
    }

    @Override
    public DispensationResponseDto reverseDispensation(
            DispensationId id,
            ReverseDispensationCommand command
    ) {
        Objects.requireNonNull(id, "DispensationId cannot be null");
        Objects.requireNonNull(command, "ReverseDispensationCommand cannot be null");

        Dispensation dispensation = dispensationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new DispensationNotFoundException(id));

        dispensation.reverse(command.reason());
        Dispensation updated = dispensationRepository.save(dispensation);
        return DispensationResponseDto.fromDomain(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public DispensationResponseDto getDispensationById(DispensationId id) {
        Objects.requireNonNull(id, "DispensationId cannot be null");

        return dispensationRepository.findById(id)
                .map(DispensationResponseDto::fromDomain)
                .orElseThrow(() -> new DispensationNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public InfinityPaginationResponse<DispensationResponseDto> getDispensations(
            DispensationFilter filter,
            PaginationQuery pagination
    ) {
        DispensationFilter effectiveFilter = filter != null
                ? filter
                : DispensationFilter.empty();

        PaginationQuery effectivePagination = pagination != null
                ? pagination
                : PaginationQuery.of(null, null, null, null);

        PagedResult<Dispensation> result = dispensationRepository.findAll(
                effectiveFilter,
                effectivePagination
        );

        return InfinityPaginationResponse.from(
                result,
                effectivePagination,
                DispensationResponseDto::fromDomain
        );
    }
}
