package com.assetms.model;

public class Asset {
    public enum Status { AVAILABLE, ALLOCATED, MAINTENANCE }

    private String assetId;
    private String assetName;
    private String category;
    private String brand;
    private String model;
    private String purchaseDate;
    private double cost;
    private Status status;

    public Asset(String assetId, String assetName, String category, String brand, String model,
                 String purchaseDate, double cost, Status status) {
        this.assetId = assetId;
        this.assetName = assetName;
        this.category = category;
        this.brand = brand;
        this.model = model;
        this.purchaseDate = purchaseDate;
        this.cost = cost;
        this.status = status;
    }

    public String getAssetId() { return assetId; }
    public void setAssetId(String assetId) { this.assetId = assetId; }
    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(String purchaseDate) { this.purchaseDate = purchaseDate; }
    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    @Override
    public String toString() { return assetId + " - " + assetName; }
}
