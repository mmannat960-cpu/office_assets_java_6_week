package com.assetms.model;

public class AssetReturn {
    private String allocationId;
    private String employeeId;
    private String assetId;
    private String returnDate;
    private String condition; // Good / Damaged

    public AssetReturn(String allocationId, String employeeId, String assetId,
                       String returnDate, String condition) {
        this.allocationId = allocationId;
        this.employeeId = employeeId;
        this.assetId = assetId;
        this.returnDate = returnDate;
        this.condition = condition;
    }

    public String getAllocationId() { return allocationId; }
    public void setAllocationId(String allocationId) { this.allocationId = allocationId; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getAssetId() { return assetId; }
    public void setAssetId(String assetId) { this.assetId = assetId; }
    public String getReturnDate() { return returnDate; }
    public void setReturnDate(String returnDate) { this.returnDate = returnDate; }
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
}
