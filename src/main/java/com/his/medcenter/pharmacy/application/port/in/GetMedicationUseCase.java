package com.his.medcenter.pharmacy.application.port.in;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.pharmacy.application.dto.MedicationResponseDto;
import com.his.medcenter.pharmacy.domain.model.MedicationFilter;
import com.his.medcenter.pharmacy.domain.model.MedicationId;

import java.util.List;

public interface GetMedicationUseCase {

    // ── Single-entity lookups ────────────────────────────────────────────

    MedicationResponseDto getMedicationById(MedicationId id);

    MedicationResponseDto getMedicationByCode(String code);

    // ── Collection queries ───────────────────────────────────────────────

    List<MedicationResponseDto> getAllMedications();

    List<MedicationResponseDto> getAllActiveMedications();

    InfinityPaginationResponse<MedicationResponseDto> getMedications(
            MedicationFilter filter,
            PaginationQuery pagination
    );

    // ── Search queries ──────────────────────────────────────────────────

    List<MedicationResponseDto> searchMedicationsByName(String name);

    List<MedicationResponseDto> searchMedicationsByGenericName(String genericName);
}