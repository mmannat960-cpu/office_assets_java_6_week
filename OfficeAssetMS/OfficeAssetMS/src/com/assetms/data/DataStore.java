package com.assetms.data;

import com.assetms.model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DataStore {
    private static DataStore instance;

    private List<Employee> employees = new ArrayList<>();
    private List<Asset> assets = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();
    private List<Vendor> vendors = new ArrayList<>();
    private List<Allocation> allocations = new ArrayList<>();
    private List<AssetReturn> returns = new ArrayList<>();

    private int empCounter = 1001;
    private int astCounter = 2001;
    private int catCounter = 3001;
    private int venCounter = 4001;
    private int alcCounter = 5001;

    private DataStore() {
        loadSampleData();
    }

    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    private void loadSampleData() {
        categories.add(new Category("CAT-3001", "Laptop"));
        categories.add(new Category("CAT-3002", "Desktop"));
        categories.add(new Category("CAT-3003", "Printer"));
        categories.add(new Category("CAT-3004", "Projector"));
        categories.add(new Category("CAT-3005", "Router"));
        categories.add(new Category("CAT-3006", "Monitor"));
        catCounter = 3007;

        employees.add(new Employee("EMP-1001", "Alice Johnson", "IT", "alice@company.com", "555-1001"));
        employees.add(new Employee("EMP-1002", "Bob Smith", "HR", "bob@company.com", "555-1002"));
        employees.add(new Employee("EMP-1003", "Carol Davis", "Finance", "carol@company.com", "555-1003"));
        empCounter = 1004;

        assets.add(new Asset("AST-2001", "Dell Latitude 5520", "Laptop", "Dell", "Latitude 5520", "2023-01-15", 1200.00, Asset.Status.ALLOCATED));
        assets.add(new Asset("AST-2002", "HP LaserJet Pro", "Printer", "HP", "LaserJet Pro M404", "2022-06-10", 350.00, Asset.Status.AVAILABLE));
        assets.add(new Asset("AST-2003", "Cisco Router 2900", "Router", "Cisco", "2900 Series", "2021-11-20", 800.00, Asset.Status.AVAILABLE));
        assets.add(new Asset("AST-2004", "Dell OptiPlex 7090", "Desktop", "Dell", "OptiPlex 7090", "2023-03-05", 950.00, Asset.Status.ALLOCATED));
        assets.add(new Asset("AST-2005", "Epson EB-X51", "Projector", "Epson", "EB-X51", "2022-09-01", 650.00, Asset.Status.MAINTENANCE));
        astCounter = 2006;

        vendors.add(new Vendor("VEN-4001", "Tech Solutions Inc", "123 Main St, NY", "555-4001", "tech@solutions.com"));
        vendors.add(new Vendor("VEN-4002", "Office Supplies Co", "456 Elm Ave, LA", "555-4002", "info@officesupplies.com"));
        venCounter = 4003;

        allocations.add(new Allocation("ALC-5001", "EMP-1001", "AST-2001", "2024-01-10", "2024-07-10", "Active"));
        allocations.add(new Allocation("ALC-5002", "EMP-1002", "AST-2004", "2024-02-01", "2024-08-01", "Active"));
        alcCounter = 5003;
    }

    // ── Employee ────────────────────────────────────────────────────────────────
    public String nextEmpId() { return "EMP-" + empCounter++; }
    public List<Employee> getEmployees() { return employees; }
    public void addEmployee(Employee e) { employees.add(e); }
    public void updateEmployee(Employee updated) {
        for (int i = 0; i < employees.size(); i++)
            if (employees.get(i).getEmployeeId().equals(updated.getEmployeeId())) { employees.set(i, updated); return; }
    }
    public void deleteEmployee(String id) { employees.removeIf(e -> e.getEmployeeId().equals(id)); }
    public List<Employee> searchEmployees(String query) {
        String q = query.toLowerCase();
        return employees.stream().filter(e ->
            e.getEmployeeId().toLowerCase().contains(q) ||
            e.getName().toLowerCase().contains(q) ||
            e.getDepartment().toLowerCase().contains(q) ||
            e.getEmail().toLowerCase().contains(q)
        ).collect(Collectors.toList());
    }

    // ── Asset ───────────────────────────────────────────────────────────────────
    public String nextAstId() { return "AST-" + astCounter++; }
    public List<Asset> getAssets() { return assets; }
    public void addAsset(Asset a) { assets.add(a); }
    public void updateAsset(Asset updated) {
        for (int i = 0; i < assets.size(); i++)
            if (assets.get(i).getAssetId().equals(updated.getAssetId())) { assets.set(i, updated); return; }
    }
    public void deleteAsset(String id) { assets.removeIf(a -> a.getAssetId().equals(id)); }
    public List<Asset> searchAssets(String query) {
        String q = query.toLowerCase();
        return assets.stream().filter(a ->
            a.getAssetId().toLowerCase().contains(q) ||
            a.getAssetName().toLowerCase().contains(q) ||
            a.getCategory().toLowerCase().contains(q) ||
            a.getBrand().toLowerCase().contains(q)
        ).collect(Collectors.toList());
    }
    public List<Asset> getAvailableAssets() {
        return assets.stream().filter(a -> a.getStatus() == Asset.Status.AVAILABLE).collect(Collectors.toList());
    }
    public List<Asset> getMaintenanceAssets() {
        return assets.stream().filter(a -> a.getStatus() == Asset.Status.MAINTENANCE).collect(Collectors.toList());
    }
    public Asset findAsset(String id) { return assets.stream().filter(a -> a.getAssetId().equals(id)).findFirst().orElse(null); }

    // ── Category ────────────────────────────────────────────────────────────────
    public String nextCatId() { return "CAT-" + catCounter++; }
    public List<Category> getCategories() { return categories; }
    public void addCategory(Category c) { categories.add(c); }
    public void updateCategory(Category updated) {
        for (int i = 0; i < categories.size(); i++)
            if (categories.get(i).getCategoryId().equals(updated.getCategoryId())) { categories.set(i, updated); return; }
    }
    public void deleteCategory(String id) { categories.removeIf(c -> c.getCategoryId().equals(id)); }
    public List<Category> searchCategories(String query) {
        String q = query.toLowerCase();
        return categories.stream().filter(c ->
            c.getCategoryId().toLowerCase().contains(q) ||
            c.getCategoryName().toLowerCase().contains(q)
        ).collect(Collectors.toList());
    }

    // ── Vendor ──────────────────────────────────────────────────────────────────
    public String nextVenId() { return "VEN-" + venCounter++; }
    public List<Vendor> getVendors() { return vendors; }
    public void addVendor(Vendor v) { vendors.add(v); }
    public void updateVendor(Vendor updated) {
        for (int i = 0; i < vendors.size(); i++)
            if (vendors.get(i).getVendorId().equals(updated.getVendorId())) { vendors.set(i, updated); return; }
    }
    public void deleteVendor(String id) { vendors.removeIf(v -> v.getVendorId().equals(id)); }
    public List<Vendor> searchVendors(String query) {
        String q = query.toLowerCase();
        return vendors.stream().filter(v ->
            v.getVendorId().toLowerCase().contains(q) ||
            v.getVendorName().toLowerCase().contains(q) ||
            v.getEmail().toLowerCase().contains(q)
        ).collect(Collectors.toList());
    }

    // ── Allocation ──────────────────────────────────────────────────────────────
    public String nextAlcId() { return "ALC-" + alcCounter++; }
    public List<Allocation> getAllocations() { return allocations; }
    public void addAllocation(Allocation a) { allocations.add(a); }
    public void updateAllocation(Allocation updated) {
        for (int i = 0; i < allocations.size(); i++)
            if (allocations.get(i).getAllocationId().equals(updated.getAllocationId())) { allocations.set(i, updated); return; }
    }
    public List<Allocation> getActiveAllocations() {
        return allocations.stream().filter(a -> "Active".equals(a.getStatus())).collect(Collectors.toList());
    }
    public Allocation findAllocation(String id) {
        return allocations.stream().filter(a -> a.getAllocationId().equals(id)).findFirst().orElse(null);
    }

    // ── Returns ─────────────────────────────────────────────────────────────────
    public List<AssetReturn> getReturns() { return returns; }
    public void addReturn(AssetReturn r) { returns.add(r); }

    // ── Employee lookup ─────────────────────────────────────────────────────────
    public Employee findEmployee(String id) {
        return employees.stream().filter(e -> e.getEmployeeId().equals(id)).findFirst().orElse(null);
    }
}
