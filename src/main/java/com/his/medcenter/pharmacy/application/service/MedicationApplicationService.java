package com.his.medcenter.pharmacy.application.service;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.pharmacy.application.dto.CreateMedicationCommand;
import com.his.medcenter.pharmacy.application.dto.MedicationResponseDto;
import com.his.medcenter.pharmacy.application.port.in.CreateMedicationUseCase;
import com.his.medcenter.pharmacy.application.port.in.GetMedicationUseCase;
import com.his.medcenter.pharmacy.domain.exception.MedicationAlreadyExistsException;
import com.his.medcenter.pharmacy.domain.exception.MedicationNotFoundException;
import com.his.medcenter.pharmacy.domain.model.Medication;
import com.his.medcenter.pharmacy.domain.model.MedicationFilter;
import com.his.medcenter.pharmacy.domain.model.MedicationId;
import com.his.medcenter.pharmacy.domain.repository.MedicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class MedicationApplicationService implements
        CreateMedicationUseCase,
        GetMedicationUseCase {

    private final MedicationRepository medicationRepository;

    public MedicationApplicationService(MedicationRepository medicationRepository) {
        this.medicationRepository = Objects.requireNonNull(
                medicationRepository,
                "MedicationRepository cannot be null"
        );
    }

    // ── Commands ─────────────────────────────────────────────────────────

    @Override
    public MedicationResponseDto createMedication(CreateMedicationCommand command) {

        Objects.requireNonNull(command, "CreateMedicationCommand cannot be null");

        if (medicationRepository.existsByCode(command.code())) {
            throw new MedicationAlreadyExistsException(
                    "Medication already exists with code: " + command.code()
            );
        }

        Medication medication = Medication.create(
                command.code(),
                command.name(),
                command.genericName(),
                command.dosageForm(),
                command.strength(),
                command.unit(),
                command.unitPrice(),
                command.controlled()
        );

        Medication saved = medicationRepository.save(medication);

        return MedicationResponseDto.fromDomain(saved);
    }

    public MedicationResponseDto updateMedication(
            MedicationId id,
            CreateMedicationCommand command
    ) {
        Objects.requireNonNull(command, "Medication update command cannot be null");

        Medication existing = findMedicationOrThrow(id);

        // Check whether the new code belongs to another medication.
        medicationRepository.findByCode(command.code())
                .filter(medication -> !medication.getId().equals(id))
                .ifPresent(medication -> {
                    throw new MedicationAlreadyExistsException(
                            "Medication already exists with code: " + command.code()
                    );
                });

        existing.updateDetails(
                command.code(),
                command.name(),
                command.genericName(),
                command.dosageForm(),
                command.strength(),
                command.unit(),
                command.unitPrice(),
                command.controlled()
        );

        Medication updated = medicationRepository.save(existing);

        return MedicationResponseDto.fromDomain(updated);
    }

    public MedicationResponseDto activateMedication(MedicationId id) {
        Medication medication = findMedicationOrThrow(id);

        medication.activate();

        Medication updated = medicationRepository.save(medication);

        return MedicationResponseDto.fromDomain(updated);
    }

    public MedicationResponseDto deactivateMedication(MedicationId id) {
        Medication medication = findMedicationOrThrow(id);

        medication.deactivate();

        Medication updated = medicationRepository.save(medication);

        return MedicationResponseDto.fromDomain(updated);
    }

    // ── Single-entity lookups ─────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public MedicationResponseDto getMedicationById(MedicationId id) {
        return MedicationResponseDto.fromDomain(findMedicationOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public MedicationResponseDto getMedicationByCode(String code) {
        return medicationRepository.findByCode(code)
                .map(MedicationResponseDto::fromDomain)
                .orElseThrow(() -> new MedicationNotFoundException(
                        "Medication not found with code: " + code
                ));
    }

    // ── Collection queries ────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<MedicationResponseDto> getAllMedications() {
        return medicationRepository.findAll().stream()
                .map(MedicationResponseDto::fromDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicationResponseDto> getAllActiveMedications() {
        return medicationRepository.findAllActive().stream()
                .map(MedicationResponseDto::fromDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InfinityPaginationResponse<MedicationResponseDto> getMedications(
            MedicationFilter filter,
            PaginationQuery pagination
    ) {
        MedicationFilter effectiveFilter = filter != null
                ? filter
                : MedicationFilter.empty();

        PaginationQuery effectivePagination = pagination != null
                ? pagination
                : PaginationQuery.of(null, null, null, null);

        PagedResult<Medication> result = medicationRepository.findAll(
                effectiveFilter,
                effectivePagination
        );

        return InfinityPaginationResponse.from(
                result,
                effectivePagination,
                MedicationResponseDto::fromDomain
        );
    }

    // ── Search queries ───────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<MedicationResponseDto> searchMedicationsByName(String name) {
        return medicationRepository.findByNameContainingIgnoreCase(name).stream()
                .map(MedicationResponseDto::fromDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicationResponseDto> searchMedicationsByGenericName(String genericName) {
        return medicationRepository.findByGenericNameContainingIgnoreCase(genericName).stream()
                .map(MedicationResponseDto::fromDomain)
                .toList();
    }

    // ── Internal helpers ─────────────────────────────────────────────────

    private Medication findMedicationOrThrow(MedicationId id) {
        Objects.requireNonNull(id, "MedicationId cannot be null");

        return medicationRepository.findById(id)
                .orElseThrow(() -> new MedicationNotFoundException(id));
    }
}