package com.insanebiz.platform.dto.response;

import java.util.ArrayList;
import java.util.List;

public class BulkOnboardResponse {
    
    private Integer totalRecords;
    private Integer successCount;
    private Integer failureCount;
    private List<RowError> errors;
    
    public BulkOnboardResponse() {
        this.errors = new ArrayList<>();
    }
    
    public BulkOnboardResponse(Integer totalRecords, Integer successCount, Integer failureCount) {
        this.totalRecords = totalRecords;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.errors = new ArrayList<>();
    }
    
    public Integer getTotalRecords() {
        return totalRecords;
    }
    
    public void setTotalRecords(Integer totalRecords) {
        this.totalRecords = totalRecords;
    }
    
    public Integer getSuccessCount() {
        return successCount;
    }
    
    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
    }
    
    public Integer getFailureCount() {
        return failureCount;
    }
    
    public void setFailureCount(Integer failureCount) {
        this.failureCount = failureCount;
    }
    
    public List<RowError> getErrors() {
        return errors;
    }
    
    public void setErrors(List<RowError> errors) {
        this.errors = errors;
    }
    
    public void addError(RowError error) {
        this.errors.add(error);
    }
    
    // Nested class for row-level errors
    public static class RowError {
        private Integer rowNumber;
        private String email;
        private String errorMessage;
        
        public RowError() {
        }
        
        public RowError(Integer rowNumber, String email, String errorMessage) {
            this.rowNumber = rowNumber;
            this.email = email;
            this.errorMessage = errorMessage;
        }
        
        public Integer getRowNumber() {
            return rowNumber;
        }
        
        public void setRowNumber(Integer rowNumber) {
            this.rowNumber = rowNumber;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
        
        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
