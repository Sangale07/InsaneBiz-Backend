package com.insanebiz.platform.dto.request;

public class BulkOnboardRequest {
    
    private String fileName;
    private Integer totalRows;
    private Boolean skipHeaderRow = true;
    
    public BulkOnboardRequest() {
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public Integer getTotalRows() {
        return totalRows;
    }
    
    public void setTotalRows(Integer totalRows) {
        this.totalRows = totalRows;
    }
    
    public Boolean getSkipHeaderRow() {
        return skipHeaderRow;
    }
    
    public void setSkipHeaderRow(Boolean skipHeaderRow) {
        this.skipHeaderRow = skipHeaderRow;
    }
}
