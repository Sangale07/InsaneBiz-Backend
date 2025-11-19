package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.TenantEnquiryRequest;
import com.insanebiz.platform.dto.response.TenantEnquiryResponse;
import com.insanebiz.platform.entity.TenantEnquiry;
import com.insanebiz.platform.exception.BusinessException;
import com.insanebiz.platform.exception.ResourceNotFoundException;
import com.insanebiz.platform.repository.TenantEnquiryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of TenantEnquiryService.
 * Manages tenant enquiries from prospective clients.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TenantEnquiryServiceImpl implements TenantEnquiryService {

    private final TenantEnquiryRepository tenantEnquiryRepository;

    @Override
    @Transactional
    public TenantEnquiryResponse createEnquiry(TenantEnquiryRequest request) {
        log.info("Creating tenant enquiry for company: {}", request.getCompanyName());

        // Check for duplicate email
        tenantEnquiryRepository.findByEmail(request.getEmail())
                .ifPresent(existing -> {
                    throw new BusinessException(
                            "DUPLICATE_ENQUIRY",
                            "An enquiry with email " + request.getEmail() + " already exists"
                    );
                });

        // Create new enquiry entity
        TenantEnquiry enquiry = new TenantEnquiry();
        enquiry.setCompanyName(request.getCompanyName());
        enquiry.setContactPerson(request.getContactPerson());
        enquiry.setEmail(request.getEmail());
        enquiry.setPhone(request.getPhone());
        enquiry.setIndustry(request.getIndustry());
        enquiry.setCountry(request.getCountry());
        enquiry.setState(request.getState());
        enquiry.setCity(request.getCity());
        enquiry.setMessage(request.getMessage());
        enquiry.setSource(request.getSource());
        enquiry.setStatus("New");

        // Save enquiry
        TenantEnquiry savedEnquiry = tenantEnquiryRepository.save(enquiry);
        
        log.info("Tenant enquiry created with ID: {} for company: {}", 
                savedEnquiry.getId(), savedEnquiry.getCompanyName());

        return mapToResponse(savedEnquiry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantEnquiryResponse> getEnquiries(String status) {
        log.debug("Retrieving tenant enquiries with status filter: {}", status);

        List<TenantEnquiry> enquiries;
        if (status != null && !status.trim().isEmpty()) {
            enquiries = tenantEnquiryRepository.findByStatus(status);
        } else {
            enquiries = tenantEnquiryRepository.findAll();
        }

        return enquiries.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TenantEnquiryResponse updateEnquiryStatus(Integer enquiryId, String newStatus) {
        log.info("Updating enquiry {} status to: {}", enquiryId, newStatus);

        TenantEnquiry enquiry = tenantEnquiryRepository.findById(enquiryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tenant enquiry not found with ID: " + enquiryId
                ));

        enquiry.setStatus(newStatus);
        TenantEnquiry updatedEnquiry = tenantEnquiryRepository.save(enquiry);

        log.info("Enquiry {} status updated to: {}", enquiryId, newStatus);

        return mapToResponse(updatedEnquiry);
    }

    /**
     * Maps TenantEnquiry entity to TenantEnquiryResponse DTO.
     */
    private TenantEnquiryResponse mapToResponse(TenantEnquiry enquiry) {
        TenantEnquiryResponse response = new TenantEnquiryResponse();
        response.setId(enquiry.getId());
        response.setCompanyName(enquiry.getCompanyName());
        response.setContactPerson(enquiry.getContactPerson());
        response.setEmail(enquiry.getEmail());
        response.setPhone(enquiry.getPhone());
        response.setIndustry(enquiry.getIndustry());
        response.setCountry(enquiry.getCountry());
        response.setState(enquiry.getState());
        response.setCity(enquiry.getCity());
        response.setMessage(enquiry.getMessage());
        response.setSource(enquiry.getSource());
        response.setStatus(enquiry.getStatus());
        response.setCreatedAt(enquiry.getCreatedAt());
        response.setUpdatedAt(enquiry.getUpdatedAt());
        return response;
    }
}
