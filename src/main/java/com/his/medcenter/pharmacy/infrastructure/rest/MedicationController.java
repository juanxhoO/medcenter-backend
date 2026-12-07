package com.his.medcenter.pharmacy.infrastructure.rest;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.pharmacy.application.dto.MedicationResponseDto;
import com.his.medcenter.pharmacy.application.port.in.CreateMedicationUseCase;
import com.his.medcenter.pharmacy.application.port.in.GetMedicationUseCase;
import com.his.medcenter.pharmacy.application.service.MedicationApplicationService;
import com.his.medcenter.pharmacy.domain.model.MedicationId;
import com.his.medcenter.pharmacy.infrastructure.rest.dto.CreateMedicationRequest;
import com.his.medcenter.pharmacy.infrastructure.rest.dto.MedicationQueryRequest;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/pharmacy/medications")
public class MedicationController {

    private final CreateMedicationUseCase createMedicationUseCase;
    private final GetMedicationUseCase getMedicationUseCase;
    private final MedicationApplicationService medicationApplicationService;

    public MedicationController(
            CreateMedicationUseCase createMedicationUseCase,
            GetMedicationUseCase getMedicationUseCase,
            MedicationApplicationService medicationApplicationService
    ) {
        this.createMedicationUseCase = createMedicationUseCase;
        this.getMedicationUseCase = getMedicationUseCase;
        this.medicationApplicationService = medicationApplicationService;
    }

    // ── Commands ─────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<MedicationResponseDto> createMedication(
            @Valid @RequestBody CreateMedicationRequest request
    ) {
        MedicationResponseDto created =
                createMedicationUseCase.createMedication(request.toCommand());

        URI location = URI.create("/api/v1/pharmacy/medications/" + created.id());

        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicationResponseDto> updateMedication(
            @PathVariable Long id,
            @Valid @RequestBody CreateMedicationRequest request
    ) {
        MedicationResponseDto updated =
                medicationApplicationService.updateMedication(
                        MedicationId.of(id),
                        request.toCommand()
                );

        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<Void> activateMedication(@PathVariable Long id) {
        medicationApplicationService.activateMedication(MedicationId.of(id));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateMedication(@PathVariable Long id) {
        medicationApplicationService.deactivateMedication(MedicationId.of(id));
        return ResponseEntity.noContent().build();
    }

    // ── Filtered and paginated lookup ────────────────────────────────────

    @GetMapping
    public ResponseEntity<InfinityPaginationResponse<MedicationResponseDto>> getMedications(
            @ParameterObject @ModelAttribute MedicationQueryRequest query
    ) {
        InfinityPaginationResponse<MedicationResponseDto> response =
                getMedicationUseCase.getMedications(
                        query.toFilter(),
                        query.toPagination()
                );

        return ResponseEntity.ok(response);
    }

    // ── Single-entity lookups ────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<MedicationResponseDto> getMedicationById(
            @PathVariable Long id
    ) {
        MedicationResponseDto medication =
                getMedicationUseCase.getMedicationById(MedicationId.of(id));

        return ResponseEntity.ok(medication);
    }
}
