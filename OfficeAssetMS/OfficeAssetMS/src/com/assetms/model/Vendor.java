package com.assetms.model;

public class Vendor {
    private String vendorId;
    private String vendorName;
    private String address;
    private String phone;
    private String email;

    public Vendor(String vendorId, String vendorName, String address, String phone, String email) {
        this.vendorId = vendorId;
        this.vendorName = vendorName;
        this.address = address;
        this.phone = phone;
        this.email = email;
    }

    public String getVendorId() { return vendorId; }
    public void setVendorId(String vendorId) { this.vendorId = vendorId; }
    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() { return vendorId + " - " + vendorName; }
}
