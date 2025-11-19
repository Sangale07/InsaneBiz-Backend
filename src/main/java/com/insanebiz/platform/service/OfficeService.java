package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.OfficeRequest;
import com.insanebiz.platform.dto.response.OfficeResponse;
import com.insanebiz.platform.entity.RecordStatus;

import java.util.List;

/**
 * Service interface for office management operations.
 * Handles creation, retrieval, and updates of office locations within a tenant.
 */
public interface OfficeService {

    /**
     * Creates a new office for a tenant.
     *
     * @param tenantId The tenant ID
     * @param request  The office creation request
     * @return The created office response
     */
    OfficeResponse createOffice(Integer tenantId, OfficeRequest request);

    /**
     * Retrieves all offices for a tenant filtered by status.
     *
     * @param tenantId The tenant ID
     * @param status   The office status filter (optional)
     * @return List of office responses
     */
    List<OfficeResponse> getOffices(Integer tenantId, RecordStatus status);

    /**
     * Updates an existing office.
     *
     * @param tenantId The tenant ID
     * @param officeId The office ID
     * @param request  The office update request
     * @return The updated office response
     */
    OfficeResponse updateOffice(Integer tenantId, Integer officeId, OfficeRequest request);
}
