package com.assetms.model;

public class Allocation {
    private String allocationId;
    private String employeeId;
    private String assetId;
    private String allocationDate;
    private String expectedReturnDate;
    private String status; // Active / Returned

    public Allocation(String allocationId, String employeeId, String assetId,
                      String allocationDate, String expectedReturnDate, String status) {
        this.allocationId = allocationId;
        this.employeeId = employeeId;
        this.assetId = assetId;
        this.allocationDate = allocationDate;
        this.expectedReturnDate = expectedReturnDate;
        this.status = status;
    }

    public String getAllocationId() { return allocationId; }
    public void setAllocationId(String allocationId) { this.allocationId = allocationId; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getAssetId() { return assetId; }
    public void setAssetId(String assetId) { this.assetId = assetId; }
    public String getAllocationDate() { return allocationDate; }
    public void setAllocationDate(String allocationDate) { this.allocationDate = allocationDate; }
    public String getExpectedReturnDate() { return expectedReturnDate; }
    public void setExpectedReturnDate(String expectedReturnDate) { this.expectedReturnDate = expectedReturnDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() { return allocationId; }
}
