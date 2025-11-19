package com.insanebiz.platform.controller;

import com.insanebiz.platform.dto.response.TenantEnquiryResponse;
import com.insanebiz.platform.service.TenantEnquiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for tenant enquiry management.
 * Handles enquiry listing and status updates for sales/admin team.
 */
@RestController
@RequestMapping("/api/v1/enquiries")
@RequiredArgsConstructor
public class TenantEnquiryController {

    private final TenantEnquiryService tenantEnquiryService;

    /**
     * Retrieves all tenant enquiries, optionally filtered by status.
     * SuperAdmin only operation.
     *
     * @param status Optional status filter
     * @return 200 OK with list of enquiries
     */
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<TenantEnquiryResponse>> getEnquiries(
            @RequestParam(required = false) String status) {
        List<TenantEnquiryResponse> enquiries = tenantEnquiryService.getEnquiries(status);
        return ResponseEntity.ok(enquiries);
    }

    /**
     * Updates the status of a tenant enquiry.
     * SuperAdmin only operation.
     *
     * @param enquiryId The enquiry ID
     * @param request   Request body containing new status
     * @return 200 OK with updated enquiry
     */
    @PatchMapping("/{enquiryId}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<TenantEnquiryResponse> updateEnquiryStatus(
            @PathVariable Integer enquiryId,
            @RequestBody Map<String, String> request) {
        String newStatus = request.get("status");
        TenantEnquiryResponse response = tenantEnquiryService.updateEnquiryStatus(enquiryId, newStatus);
        return ResponseEntity.ok(response);
    }
}
