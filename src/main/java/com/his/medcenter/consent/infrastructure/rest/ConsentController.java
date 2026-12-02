package com.his.medcenter.consent.infrastructure.rest;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.consent.application.dto.ConsentResponseDto;
import com.his.medcenter.consent.application.port.in.CreateConsentUseCase;
import com.his.medcenter.consent.application.port.in.GetConsentUseCase;
import com.his.medcenter.consent.application.service.ConsentApplicationService;
import com.his.medcenter.consent.domain.model.ConsentId;
import com.his.medcenter.consent.infrastructure.rest.dto.ConsentQueryRequest;
import com.his.medcenter.consent.infrastructure.rest.dto.CreateConsentRequest;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/consents")
public class ConsentController {

    private final CreateConsentUseCase createConsentUseCase;
    private final GetConsentUseCase getConsentUseCase;
    private final ConsentApplicationService consentApplicationService;

    public ConsentController(
            CreateConsentUseCase createConsentUseCase,
            GetConsentUseCase getConsentUseCase,
            ConsentApplicationService consentApplicationService
    ) {
        this.createConsentUseCase = createConsentUseCase;
        this.getConsentUseCase = getConsentUseCase;
        this.consentApplicationService = consentApplicationService;
    }

    @PostMapping
    public ResponseEntity<ConsentResponseDto> createConsent(
            @Valid @RequestBody CreateConsentRequest request
    ) {
        ConsentResponseDto created = createConsentUseCase.createConsent(request.toCommand());
        URI location = URI.create("/api/v1/consents/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/{id}/revoke")
    public ResponseEntity<Void> revokeConsent(@PathVariable UUID id) {
        consentApplicationService.revokeConsent(ConsentId.of(id));
    return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Void> rejectConsent(@PathVariable UUID id) {
        consentApplicationService.revokeConsent(ConsentId.of(id));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<Void> acceptConsent(@PathVariable UUID id) {
        consentApplicationService.revokeConsent(ConsentId.of(id));
        return ResponseEntity.noContent().build();
    }

    // ── Filtered & paginated lookup ─────────────────────────────────────
    @GetMapping
    public ResponseEntity<InfinityPaginationResponse<ConsentResponseDto>> getConsents(
            @ParameterObject @ModelAttribute ConsentQueryRequest query
    ) {
        InfinityPaginationResponse<ConsentResponseDto> response = getConsentUseCase.getConsents(
                query.toFilter(),
                query.toPagination()
        );
        return ResponseEntity.ok(response);
    }

    // ── Single-entity lookups ────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<ConsentResponseDto> getConsentById(@PathVariable UUID id) {
        ConsentResponseDto consent = getConsentUseCase.getConsentById(ConsentId.of(id));
        return ResponseEntity.ok(consent);
    }

//     @GetMapping("/by-document-hash/{documentHash}")
//     public ResponseEntity<ConsentResponseDto> getConsentByDocumentHash(
//             @PathVariable String documentHash
//     ) {
//         ConsentResponseDto consent = getConsentUseCase.getConsentByDocumentHash(documentHash);
//         return ResponseEntity.ok(consent);
//     }

    // ── Patient-scoped queries ───────────────────────────────────────────

//     @GetMapping("/by-patient/{patientId}")
//     public ResponseEntity<List<ConsentResponseDto>> getConsentsByPatientId(
//             @PathVariable UUID patientId
//     ) {
//         List<ConsentResponseDto> consents =
//                 getConsentUseCase.getConsentsByPatientId(PatientId.of(patientId));
//         return ResponseEntity.ok(consents);
//     }

//     @GetMapping("/by-patient/{patientId}/active")
//     public ResponseEntity<List<ConsentResponseDto>> getActiveConsentsByPatientId(
//             @PathVariable UUID patientId
//     ) {
//         List<ConsentResponseDto> consents =
//                 getConsentUseCase.getActiveConsentsByPatientId(PatientId.of(patientId));
//         return ResponseEntity.ok(consents);
//     }

//     @GetMapping("/by-patient/{patientId}/active/by-type/{consentType}")
//     public ResponseEntity<List<ConsentResponseDto>> getActiveConsentsByPatientIdAndType(
//             @PathVariable UUID patientId,
//             @PathVariable ConsentType consentType
//     ) {
//         List<ConsentResponseDto> consents =
//                 getConsentUseCase.getActiveConsentsByPatientIdAndType(
//                         PatientId.of(patientId), consentType);
//         return ResponseEntity.ok(consents);
//     }

    // ── Recipient-scoped queries ─────────────────────────────────────────

//     @GetMapping("/granted-to/{grantedToUserId}")
//     public ResponseEntity<List<ConsentResponseDto>> getActiveConsentsByGrantedToUserId(
//             @PathVariable UUID grantedToUserId
//     ) {
//         List<ConsentResponseDto> consents =
//                 getConsentUseCase.getActiveConsentsByGrantedToUserId(grantedToUserId);
//         return ResponseEntity.ok(consents);
//     }

//     @GetMapping("/by-patient/{patientId}/granted-to/{grantedToUserId}")
//     public ResponseEntity<List<ConsentResponseDto>> getActiveConsentsByPatientIdAndGrantedToUserId(
//             @PathVariable UUID patientId,
//             @PathVariable UUID grantedToUserId
//     ) {
//         List<ConsentResponseDto> consents =
//                 getConsentUseCase.getActiveConsentsByPatientIdAndGrantedToUserId(
//                         PatientId.of(patientId), grantedToUserId);
//         return ResponseEntity.ok(consents);
//     }
}