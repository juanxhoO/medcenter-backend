package com.his.medcenter.pharmacy.infrastructure.rest;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.pharmacy.application.dto.DispensationResponseDto;
import com.his.medcenter.pharmacy.application.port.in.CreateDispensationUseCase;
import com.his.medcenter.pharmacy.application.port.in.GetDispensationUseCase;
import com.his.medcenter.pharmacy.application.port.in.ReverseDispensationUseCase;
import com.his.medcenter.pharmacy.domain.model.DispensationId;
import com.his.medcenter.pharmacy.infrastructure.rest.dto.CreateDispensationRequest;
import com.his.medcenter.pharmacy.infrastructure.rest.dto.DispensationQueryRequest;
import com.his.medcenter.pharmacy.infrastructure.rest.dto.ReverseDispensationRequest;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/pharmacy/dispensations")
public class DispensationController {

    private final CreateDispensationUseCase createDispensationUseCase;
    private final GetDispensationUseCase getDispensationUseCase;
    private final ReverseDispensationUseCase reverseDispensationUseCase;

    public DispensationController(
            CreateDispensationUseCase createDispensationUseCase,
            GetDispensationUseCase getDispensationUseCase,
            ReverseDispensationUseCase reverseDispensationUseCase
    ) {
        this.createDispensationUseCase = createDispensationUseCase;
        this.getDispensationUseCase = getDispensationUseCase;
        this.reverseDispensationUseCase = reverseDispensationUseCase;
    }

    // ── Commands ─────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<DispensationResponseDto> createDispensation(
            @Valid @RequestBody CreateDispensationRequest request
    ) {
        DispensationResponseDto created =
                createDispensationUseCase.createDispensation(request.toCommand());
        URI location = URI.create("/api/v1/pharmacy/dispensations/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/{id}/reverse")
    public ResponseEntity<DispensationResponseDto> reverseDispensation(
            @PathVariable Long id,
            @Valid @RequestBody ReverseDispensationRequest request
    ) {
        DispensationResponseDto reversed = reverseDispensationUseCase.reverseDispensation(
                DispensationId.of(id),
                request.toCommand()
        );
        return ResponseEntity.ok(reversed);
    }

    // ── Filtered and paginated lookup ────────────────────────────────────

    @GetMapping
    public ResponseEntity<InfinityPaginationResponse<DispensationResponseDto>> getDispensations(
            @ParameterObject @ModelAttribute DispensationQueryRequest query
    ) {
        InfinityPaginationResponse<DispensationResponseDto> response =
                getDispensationUseCase.getDispensations(query.toFilter(), query.toPagination());
        return ResponseEntity.ok(response);
    }

    // ── Single-entity lookups ────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<DispensationResponseDto> getDispensationById(@PathVariable Long id) {
        DispensationResponseDto dispensation =
                getDispensationUseCase.getDispensationById(DispensationId.of(id));
        return ResponseEntity.ok(dispensation);
    }
}
