package com.insanebiz.platform.util;

import com.insanebiz.platform.entity.EmploymentType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for parsing CSV files for bulk employee onboarding.
 * Validates CSV headers and parses employee data with row numbers.
 */
@Component
@Slf4j
public class CsvParser {

    // Expected CSV headers
    private static final String[] EXPECTED_HEADERS = {
            "firstName", "lastName", "email", "phone", "department", 
            "designation", "role", "officeCode", "joiningDate", "employmentType"
    };

    private static final DateTimeFormatter[] DATE_FORMATTERS = {
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy")
    };

    /**
     * Parses a CSV file and returns a list of employee data with row numbers.
     *
     * @param file The CSV file to parse
     * @return List of parsed employee data
     * @throws CsvParseException if the CSV is malformed or headers are invalid
     */
    public List<EmployeeData> parseEmployeeCsv(MultipartFile file) throws CsvParseException {
        log.info("Starting CSV parsing for file: {}", file.getOriginalFilename());

        if (file.isEmpty()) {
            throw new CsvParseException("CSV file is empty");
        }

        List<EmployeeData> employeeDataList = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                    .builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setIgnoreEmptyLines(true)
                    .setTrim(true)
                    .build());

            // Validate headers
            validateHeaders(csvParser.getHeaderNames());

            int rowNumber = 1; // Start from 1 (excluding header)
            for (CSVRecord record : csvParser) {
                rowNumber++;
                try {
                    EmployeeData employeeData = parseRecord(record, rowNumber);
                    employeeDataList.add(employeeData);
                } catch (Exception e) {
                    log.warn("Error parsing row {}: {}", rowNumber, e.getMessage());
                    // Create an employee data with error
                    EmployeeData errorData = new EmployeeData();
                    errorData.setRowNumber(rowNumber);
                    errorData.setParseError(e.getMessage());
                    // Try to extract email for error reporting
                    try {
                        errorData.setEmail(record.get("email"));
                    } catch (Exception ignored) {
                        errorData.setEmail("N/A");
                    }
                    employeeDataList.add(errorData);
                }
            }

            log.info("CSV parsing completed. Total rows parsed: {}", employeeDataList.size());
            return employeeDataList;

        } catch (IOException e) {
            log.error("Failed to read CSV file: {}", e.getMessage(), e);
            throw new CsvParseException("Failed to read CSV file: " + e.getMessage(), e);
        }
    }

    /**
     * Validates that the CSV headers match the expected headers.
     */
    private void validateHeaders(List<String> actualHeaders) throws CsvParseException {
        if (actualHeaders.isEmpty()) {
            throw new CsvParseException("CSV file has no headers");
        }

        List<String> missingHeaders = new ArrayList<>();
        for (String expectedHeader : EXPECTED_HEADERS) {
            if (!actualHeaders.contains(expectedHeader)) {
                missingHeaders.add(expectedHeader);
            }
        }

        if (!missingHeaders.isEmpty()) {
            throw new CsvParseException(
                    "CSV file is missing required headers: " + String.join(", ", missingHeaders) +
                    ". Expected headers: " + String.join(", ", EXPECTED_HEADERS));
        }

        log.debug("CSV headers validated successfully");
    }

    /**
     * Parses a single CSV record into EmployeeData.
     */
    private EmployeeData parseRecord(CSVRecord record, int rowNumber) {
        EmployeeData data = new EmployeeData();
        data.setRowNumber(rowNumber);

        // Parse required fields
        data.setFirstName(getRequiredField(record, "firstName", rowNumber));
        data.setLastName(record.get("lastName")); // Optional
        data.setEmail(getRequiredField(record, "email", rowNumber));
        data.setPhoneNumber(getRequiredField(record, "phone", rowNumber));
        data.setDepartmentCode(getRequiredField(record, "department", rowNumber));
        data.setDesignationName(getRequiredField(record, "designation", rowNumber));
        data.setRoleName(getRequiredField(record, "role", rowNumber));
        
        // Parse optional office code
        String officeCode = record.get("officeCode");
        if (officeCode != null && !officeCode.trim().isEmpty()) {
            data.setOfficeCode(officeCode.trim());
        }

        // Parse joining date
        String joiningDateStr = getRequiredField(record, "joiningDate", rowNumber);
        data.setJoiningDate(parseDate(joiningDateStr, rowNumber));

        // Parse employment type
        String employmentTypeStr = getRequiredField(record, "employmentType", rowNumber);
        data.setEmploymentType(parseEmploymentType(employmentTypeStr, rowNumber));

        return data;
    }

    /**
     * Gets a required field from the CSV record.
     */
    private String getRequiredField(CSVRecord record, String fieldName, int rowNumber) {
        String value = record.get(fieldName);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Row " + rowNumber + ": Required field '" + fieldName + "' is missing or empty");
        }
        return value.trim();
    }

    /**
     * Parses a date string using multiple date formats.
     */
    private LocalDate parseDate(String dateStr, int rowNumber) {
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(dateStr, formatter);
            } catch (DateTimeParseException ignored) {
                // Try next formatter
            }
        }
        throw new IllegalArgumentException(
                "Row " + rowNumber + ": Invalid date format '" + dateStr + 
                "'. Expected formats: yyyy-MM-dd, dd/MM/yyyy, MM/dd/yyyy, or dd-MM-yyyy");
    }

    /**
     * Parses employment type from string.
     */
    private EmploymentType parseEmploymentType(String typeStr, int rowNumber) {
        try {
            return EmploymentType.valueOf(typeStr.toUpperCase().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Row " + rowNumber + ": Invalid employment type '" + typeStr + 
                    "'. Valid values: FULL_TIME, PART_TIME, CONTRACT, INTERN");
        }
    }

    /**
     * Data class to hold parsed employee information from CSV.
     */
    public static class EmployeeData {
        private Integer rowNumber;
        private String firstName;
        private String lastName;
        private String email;
        private String phoneNumber;
        private String departmentCode;
        private String designationName;
        private String roleName;
        private String officeCode;
        private LocalDate joiningDate;
        private EmploymentType employmentType;
        private String parseError; // Set if parsing failed

        // Resolved IDs (populated during validation)
        private Integer departmentId;
        private Integer designationId;
        private Integer roleId;

        public EmployeeData() {
        }

        public Integer getRowNumber() {
            return rowNumber;
        }

        public void setRowNumber(Integer rowNumber) {
            this.rowNumber = rowNumber;
        }

        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }

        public void setPhoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
        }

        public String getDepartmentCode() {
            return departmentCode;
        }

        public void setDepartmentCode(String departmentCode) {
            this.departmentCode = departmentCode;
        }

        public String getDesignationName() {
            return designationName;
        }

        public void setDesignationName(String designationName) {
            this.designationName = designationName;
        }

        public String getRoleName() {
            return roleName;
        }

        public void setRoleName(String roleName) {
            this.roleName = roleName;
        }

        public String getOfficeCode() {
            return officeCode;
        }

        public void setOfficeCode(String officeCode) {
            this.officeCode = officeCode;
        }

        public LocalDate getJoiningDate() {
            return joiningDate;
        }

        public void setJoiningDate(LocalDate joiningDate) {
            this.joiningDate = joiningDate;
        }

        public EmploymentType getEmploymentType() {
            return employmentType;
        }

        public void setEmploymentType(EmploymentType employmentType) {
            this.employmentType = employmentType;
        }

        public String getParseError() {
            return parseError;
        }

        public void setParseError(String parseError) {
            this.parseError = parseError;
        }

        public Integer getDepartmentId() {
            return departmentId;
        }

        public void setDepartmentId(Integer departmentId) {
            this.departmentId = departmentId;
        }

        public Integer getDesignationId() {
            return designationId;
        }

        public void setDesignationId(Integer designationId) {
            this.designationId = designationId;
        }

        public Integer getRoleId() {
            return roleId;
        }

        public void setRoleId(Integer roleId) {
            this.roleId = roleId;
        }

        public boolean hasParseError() {
            return parseError != null && !parseError.isEmpty();
        }
    }

    /**
     * Custom exception for CSV parsing errors.
     */
    public static class CsvParseException extends Exception {
        public CsvParseException(String message) {
            super(message);
        }

        public CsvParseException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
