package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.OfficeRequest;
import com.insanebiz.platform.dto.response.OfficeResponse;
import com.insanebiz.platform.entity.Office;
import com.insanebiz.platform.entity.RecordStatus;
import com.insanebiz.platform.exception.BusinessException;
import com.insanebiz.platform.exception.ResourceNotFoundException;
import com.insanebiz.platform.exception.TenantAccessDeniedException;
import com.insanebiz.platform.repository.OfficeRepository;
import com.insanebiz.platform.security.TenantContext;
import com.insanebiz.platform.util.AuditLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of OfficeService.
 * Manages office creation, retrieval, and updates with tenant isolation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OfficeServiceImpl implements OfficeService {

    private final OfficeRepository officeRepository;
    private final AuditLogger auditLogger;

    @Override
    @Transactional
    public OfficeResponse createOffice(Integer tenantId, OfficeRequest request) {
        log.info("Creating office with code {} for tenant {}", request.getOfficeCode(), tenantId);

        // Validate tenant access
        validateTenantAccess(tenantId);

        // Validate unique office code within tenant
        officeRepository.findByTenantIdAndOfficeCode(tenantId, request.getOfficeCode())
                .ifPresent(existing -> {
                    throw new BusinessException(
                            "DUPLICATE_OFFICE_CODE",
                            "Office code " + request.getOfficeCode() + " already exists for this tenant"
                    );
                });

        // Create office entity
        Office office = new Office();
        office.setTenantId(tenantId);
        office.setOfficeCode(request.getOfficeCode());
        office.setOfficeName(request.getOfficeName());
        office.setAddress(request.getAddress());
        office.setCity(request.getCity());
        office.setState(request.getState());
        office.setCountry(request.getCountry());
        office.setStatus(RecordStatus.ACTIVE);

        Office savedOffice = officeRepository.save(office);
        log.info("Office created with ID: {}", savedOffice.getOfficeId());

        // Log audit entry
        auditLogger.logCreate(
                tenantId,
                "Office",
                savedOffice.getOfficeId().toString(),
                savedOffice,
                getCurrentUserId(),
                "Office created"
        );

        return mapToResponse(savedOffice);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfficeResponse> getOffices(Integer tenantId, RecordStatus status) {
        log.debug("Retrieving offices for tenant {} with status {}", tenantId, status);

        // Validate tenant access
        validateTenantAccess(tenantId);

        List<Office> offices;
        if (status != null) {
            offices = officeRepository.findByTenantIdAndStatus(tenantId, status);
        } else {
            // If no status filter, get all offices for tenant
            offices = officeRepository.findAll().stream()
                    .filter(office -> office.getTenantId().equals(tenantId))
                    .collect(Collectors.toList());
        }

        return offices.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OfficeResponse updateOffice(Integer tenantId, Integer officeId, OfficeRequest request) {
        log.info("Updating office {} for tenant {}", officeId, tenantId);

        // Validate tenant access
        validateTenantAccess(tenantId);

        // Find existing office
        Office office = officeRepository.findById(officeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Office not found with ID: " + officeId
                ));

        // Validate tenant ownership
        if (!office.getTenantId().equals(tenantId)) {
            throw new TenantAccessDeniedException(
                    "Office " + officeId + " does not belong to tenant " + tenantId
            );
        }

        // Store old values for audit
        Office oldOffice = new Office();
        oldOffice.setOfficeCode(office.getOfficeCode());
        oldOffice.setOfficeName(office.getOfficeName());
        oldOffice.setAddress(office.getAddress());
        oldOffice.setCity(office.getCity());
        oldOffice.setState(office.getState());
        oldOffice.setCountry(office.getCountry());

        // Check if office code is being changed and validate uniqueness
        if (!office.getOfficeCode().equals(request.getOfficeCode())) {
            officeRepository.findByTenantIdAndOfficeCode(tenantId, request.getOfficeCode())
                    .ifPresent(existing -> {
                        throw new BusinessException(
                                "DUPLICATE_OFFICE_CODE",
                                "Office code " + request.getOfficeCode() + " already exists for this tenant"
                        );
                    });
            office.setOfficeCode(request.getOfficeCode());
        }

        // Update office fields
        office.setOfficeName(request.getOfficeName());
        office.setAddress(request.getAddress());
        office.setCity(request.getCity());
        office.setState(request.getState());
        office.setCountry(request.getCountry());

        Office updatedOffice = officeRepository.save(office);
        log.info("Office {} updated successfully", officeId);

        // Log audit entry
        auditLogger.logUpdate(
                tenantId,
                "Office",
                officeId.toString(),
                oldOffice,
                updatedOffice,
                getCurrentUserId(),
                "Office updated"
        );

        return mapToResponse(updatedOffice);
    }

    /**
     * Validates tenant access for non-SuperAdmin users.
     */
    private void validateTenantAccess(Integer tenantId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return; // Let Spring Security handle authentication
        }

        // SuperAdmin can access all tenants
        if (authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_SUPER_ADMIN"))) {
            return;
        }

        // For other users, validate tenant ID matches
        Integer contextTenantId = TenantContext.getTenantId();
        if (contextTenantId == null || !contextTenantId.equals(tenantId)) {
            throw new TenantAccessDeniedException(
                    "Access denied to tenant: " + tenantId
            );
        }
    }

    /**
     * Gets the current user ID from security context.
     */
    private Integer getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails) {
            // This is a simplified approach - in real implementation, extract user ID from UserDetails
            return null;
        }
        return null;
    }

    /**
     * Maps Office entity to OfficeResponse DTO.
     */
    private OfficeResponse mapToResponse(Office office) {
        OfficeResponse response = new OfficeResponse();
        response.setOfficeId(office.getOfficeId());
        response.setTenantId(office.getTenantId());
        response.setOfficeCode(office.getOfficeCode());
        response.setOfficeName(office.getOfficeName());
        response.setAddress(office.getAddress());
        response.setCity(office.getCity());
        response.setState(office.getState());
        response.setCountry(office.getCountry());
        response.setStatus(office.getStatus());
        response.setCreatedAt(office.getCreatedAt());
        response.setUpdatedAt(office.getUpdatedAt());
        return response;
    }
}
