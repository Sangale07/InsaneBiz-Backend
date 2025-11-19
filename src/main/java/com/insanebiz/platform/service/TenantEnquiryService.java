package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.TenantEnquiryRequest;
import com.insanebiz.platform.dto.response.TenantEnquiryResponse;

import java.util.List;

/**
 * Service interface for tenant enquiry management.
 * Handles prospective client enquiries before tenant provisioning.
 */
public interface TenantEnquiryService {

    /**
     * Creates a new tenant enquiry from prospective client.
     * Validates email format and checks for duplicates.
     *
     * @param request The enquiry request details
     * @return The created enquiry response
     * @throws com.insanebiz.platform.exception.BusinessException if email already exists
     */
    TenantEnquiryResponse createEnquiry(TenantEnquiryRequest request);

    /**
     * Retrieves all enquiries, optionally filtered by status.
     *
     * @param status Optional status filter (e.g., "New", "Contacted", "Converted")
     * @return List of enquiry responses
     */
    List<TenantEnquiryResponse> getEnquiries(String status);

    /**
     * Updates the status of an existing enquiry.
     * Used for sales workflow tracking.
     *
     * @param enquiryId The enquiry ID
     * @param newStatus The new status value
     * @return The updated enquiry response
     * @throws com.insanebiz.platform.exception.ResourceNotFoundException if enquiry not found
     */
    TenantEnquiryResponse updateEnquiryStatus(Integer enquiryId, String newStatus);
}
