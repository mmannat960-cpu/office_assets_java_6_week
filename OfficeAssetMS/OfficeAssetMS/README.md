# Office Asset Management System

A Java Swing desktop application to manage office assets, employees, allocations, and maintenance.

## Build

```bash
bash build.sh
```

Requires Java 17+. Produces `OfficeAssetMS.jar`.

## Run

```bash
bash run.sh
```

or directly:

```bash
java -jar OfficeAssetMS.jar
```

## Login

| Field    | Value      |
|----------|------------|
| Username | admin      |
| Password | admin123   |

## Screens

| Screen      | Description                                      |
|-------------|--------------------------------------------------|
| Dashboard   | Overview stats and quick-access cards            |
| Employees   | Add / edit / delete employee records             |
| Assets      | Full asset CRUD with status colour coding        |
| Categories  | Manage asset categories with preset chips        |
| Vendors     | Manage vendor/supplier records                   |
| Allocation  | Allocate available assets to employees           |
| Return      | Process returns; auto-updates asset status       |
| Maintenance | View and clear maintenance queue                 |
| Reports     | Live text reports: assets, employees, allocation |

## Tech Stack

- Java 17+
- Java Swing (no external dependencies)
- In-memory data store (singleton pattern)
