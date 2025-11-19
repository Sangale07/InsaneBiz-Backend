package com.insanebiz.platform.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO for tenant enquiry submission.
 * Confirms enquiry has been received and will be processed.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SignUpResponse {

    private Integer enquiryId;
    private String message;
    private String status;

    public SignUpResponse(Integer enquiryId) {
        this.enquiryId = enquiryId;
        this.message = "Thank you for your interest! Our team will contact you shortly.";
        this.status = "New";
    }
}
