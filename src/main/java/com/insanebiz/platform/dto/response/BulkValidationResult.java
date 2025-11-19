package com.insanebiz.platform.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * Result of bulk employee validation containing errors and warnings per row.
 */
public class BulkValidationResult {
    
    private Integer totalRows;
    private Integer validRows;
    private Integer invalidRows;
    private List<ValidationError> errors;
    private List<ValidationWarning> warnings;
    
    public BulkValidationResult() {
        this.errors = new ArrayList<>();
        this.warnings = new ArrayList<>();
    }
    
    public Integer getTotalRows() {
        return totalRows;
    }
    
    public void setTotalRows(Integer totalRows) {
        this.totalRows = totalRows;
    }
    
    public Integer getValidRows() {
        return validRows;
    }
    
    public void setValidRows(Integer validRows) {
        this.validRows = validRows;
    }
    
    public Integer getInvalidRows() {
        return invalidRows;
    }
    
    public void setInvalidRows(Integer invalidRows) {
        this.invalidRows = invalidRows;
    }
    
    public List<ValidationError> getErrors() {
        return errors;
    }
    
    public void setErrors(List<ValidationError> errors) {
        this.errors = errors;
    }
    
    public void addError(ValidationError error) {
        this.errors.add(error);
    }
    
    public List<ValidationWarning> getWarnings() {
        return warnings;
    }
    
    public void setWarnings(List<ValidationWarning> warnings) {
        this.warnings = warnings;
    }
    
    public void addWarning(ValidationWarning warning) {
        this.warnings.add(warning);
    }
    
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
    
    /**
     * Validation error for a specific row.
     */
    public static class ValidationError {
        private Integer rowNumber;
        private String email;
        private String field;
        private String errorMessage;
        
        public ValidationError() {
        }
        
        public ValidationError(Integer rowNumber, String email, String field, String errorMessage) {
            this.rowNumber = rowNumber;
            this.email = email;
            this.field = field;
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
        
        public String getField() {
            return field;
        }
        
        public void setField(String field) {
            this.field = field;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
        
        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
    
    /**
     * Validation warning for a specific row.
     */
    public static class ValidationWarning {
        private Integer rowNumber;
        private String email;
        private String warningMessage;
        
        public ValidationWarning() {
        }
        
        public ValidationWarning(Integer rowNumber, String email, String warningMessage) {
            this.rowNumber = rowNumber;
            this.email = email;
            this.warningMessage = warningMessage;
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
        
        public String getWarningMessage() {
            return warningMessage;
        }
        
        public void setWarningMessage(String warningMessage) {
            this.warningMessage = warningMessage;
        }
    }
}
