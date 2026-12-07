package com.his.medcenter.consent.infrastructure.persistence.repository;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.consent.domain.model.Consent;
import com.his.medcenter.consent.domain.model.ConsentFilter;
import com.his.medcenter.consent.domain.model.ConsentId;
import com.his.medcenter.consent.domain.model.ConsentType;
import com.his.medcenter.consent.domain.repository.ConsentRepository;
import com.his.medcenter.consent.infrastructure.persistence.entity.ConsentJpaEntity;
import com.his.medcenter.consent.infrastructure.persistence.mapper.ConsentPersistenceMapper;
import com.his.medcenter.patient.domain.model.PatientId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Adapter implementing the domain's ConsentRepository port using Spring Data JPA.
 */
@Repository
public class ConsentRepositoryImpl implements ConsentRepository {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "grantedAt", "revokedAt", "consentType", "active", "version"
    );
    private static final String DEFAULT_SORT_FIELD = "grantedAt";

    private final SpringDataJpaConsentRepository jpaRepository;
    private final ConsentPersistenceMapper mapper;

    public ConsentRepositoryImpl(
            SpringDataJpaConsentRepository jpaRepository,
            ConsentPersistenceMapper mapper
    ) {
        this.jpaRepository = Objects.requireNonNull(
                jpaRepository,
                "SpringDataJpaConsentRepository cannot be null"
        );
        this.mapper = Objects.requireNonNull(
                mapper,
                "ConsentPersistenceMapper cannot be null"
        );
    }

    // ── Commands ─────────────────────────────────────────────────────────

    @Override
    public Consent save(Consent consent) {
        ConsentJpaEntity entity = mapper.toJpaEntity(consent);
        ConsentJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    // ── Single-entity lookups ────────────────────────────────────────────

    @Override
    public Optional<Consent> findById(ConsentId id) {
        return jpaRepository.findById(id.value())      // ← was id.getValue()
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Consent> findByDocumentHash(String documentHash) {
        return jpaRepository.findByDocumentHash(documentHash)
                .map(mapper::toDomain);
    }

    // ── Patient-scoped queries ───────────────────────────────────────────

    @Override
    public List<Consent> findByPatientId(PatientId patientId) {
        return jpaRepository.findByPatientId(patientId.value()).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Consent> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public PagedResult<Consent> findAll(ConsentFilter filter, PaginationQuery pagination) {
        String sortField = (pagination.sortBy() != null && ALLOWED_SORT_FIELDS.contains(pagination.sortBy()))
                ? pagination.sortBy()
                : DEFAULT_SORT_FIELD;

        Sort.Direction direction = pagination.sortDirection().isAscending()
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(
                pagination.zeroBasedPage(),
                pagination.limit(),
                Sort.by(direction, sortField)
        );

        Page<ConsentJpaEntity> page = jpaRepository.findAll(
                ConsentSpecification.withFilter(filter),
                pageable
        );

        List<Consent> items = page.getContent().stream()
                .map(mapper::toDomain)
                .toList();

        return new PagedResult<>(items, page.hasNext(), page.getTotalElements());
    }

    @Override
    public List<Consent> findActiveByPatientId(PatientId patientId) {
        return jpaRepository.findByPatientIdAndActiveTrue(patientId.value()).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Consent> findActiveByPatientIdAndType(
            PatientId patientId,
            ConsentType consentType
    ) {
        return jpaRepository
                .findByPatientIdAndConsentTypeAndActiveTrue(patientId.value(), consentType.name())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    // ── Recipient-scoped queries ─────────────────────────────────────────

    @Override
    public List<Consent> findActiveByGrantedToUserId(UUID grantedToUserId) {
        return jpaRepository.findByGrantedToUserIdAndActiveTrue(grantedToUserId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Consent> findActiveByPatientIdAndGrantedToUserId(
            PatientId patientId,
            UUID grantedToUserId
    ) {
        return jpaRepository
                .findByPatientIdAndGrantedToUserIdAndActiveTrue(
                        patientId.value(), grantedToUserId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    // ── Existence checks ─────────────────────────────────────────────────

    @Override
    public boolean existsByPatientIdAndTypeAndAndActiveTrue(   // ← matches fixed interface
            PatientId patientId,
            ConsentType consentType
    ) {
        return jpaRepository.existsByPatientIdAndConsentTypeAndActiveTrue(
                patientId.value(), consentType.name());
    }

    @Override
    public boolean existsByDocumentHash(String documentHash) {
        return jpaRepository.existsByDocumentHash(documentHash);
    }
}