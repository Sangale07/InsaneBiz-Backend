package com.insanebiz.platform.controller;

import com.insanebiz.platform.dto.request.TenantEnquiryRequest;
import com.insanebiz.platform.dto.response.TenantEnquiryResponse;
import com.insanebiz.platform.service.TenantEnquiryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Public controller for unauthenticated endpoints.
 * Handles tenant enquiries from prospective clients.
 */
@RestController
@RequestMapping("/api/v1/public")
public class PublicController {

    private final TenantEnquiryService tenantEnquiryService;

    public PublicController(TenantEnquiryService tenantEnquiryService) {
        this.tenantEnquiryService = tenantEnquiryService;
    }

    /**
     * Create a new tenant enquiry.
     * Public endpoint - no authentication required.
     *
     * @param request The tenant enquiry request
     * @return 201 Created with the created enquiry response
     */
    @PostMapping("/enquiries")
    public ResponseEntity<TenantEnquiryResponse> createEnquiry(@Valid @RequestBody TenantEnquiryRequest request) {
        TenantEnquiryResponse response = tenantEnquiryService.createEnquiry(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
