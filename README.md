# Inventory and Stock Management System

## 1. Project Description

The Inventory and Stock Management System is a Java-based console application developed to manage products, suppliers, and stock movements.

The system helps users keep track of inventory levels, manage product and supplier information, record stock operations, search for products, and generate inventory reports.

The application uses Maven for project management and file-based storage to preserve data between executions.

## 2. Technologies Used

- Java 25
- Maven
- Maven Wrapper
- JUnit 5
- Java Collections Framework
- Java Streams and Lambda Expressions
- Java NIO File API
- ScheduledExecutorService

## 3. Main Features

### Product Management

- Add new products.
- List all products.
- Update product information.
- Delete products.

### Supplier Management

- Add new suppliers.
- List suppliers.
- Update supplier information.
- Delete suppliers.
- Prevent deletion of suppliers associated with products.

### Stock Management

- Record stock-in operations.
- Record stock-out operations.
- Prevent negative stock quantities.
- Track stock movements.
- Display low-stock products.

### Product Search

- Search products by relevant information.
- Filter and sort products.

### Reports

- Generate inventory reports.
- Generate low-stock reports.
- Generate stock movement reports.
- Export stock reports to CSV.

### Data Persistence

- Store products, suppliers, and stock movements in CSV files.
- Load previously saved data when the application starts.
- Use safe file-writing operations to reduce the risk of data loss.

## 4. Project Structure

```text
Inventory-Management-System/
│
├── .mvn/
│   └── wrapper/
│
├── data/
├── reports/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── estu/
│   │           └── inventory/
│   │               ├── model/
│   │               ├── repository/
│   │               ├── storage/
│   │               ├── validation/
│   │               ├── AutoSaveManager.java
│   │               ├── Identifiable.java
│   │               ├── InputHelper.java
│   │               ├── InventoryDataManager.java
│   │               ├── Main.java
│   │               ├── ProductSearchService.java
│   │               ├── ProductService.java
│   │               ├── ReportService.java
│   │               ├── StockService.java
│   │               └── SupplierService.java
│   │
│   └── test/
│       └── java/
│
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## 5. How to Build the Project

Make sure Java 25 is installed.

### Clone the Repository

```bash
git clone https://github.com/sevvalcodes/Inventory-Management-System.git
```

### Navigate to the Project Directory

```bash
cd Inventory-Management-System
```

### Build the Project Using Maven Wrapper

On macOS and Linux:

```bash
./mvnw clean package
```

On Windows:

```bash
mvnw.cmd clean package
```

## 6. How to Run the Application

After successfully building the project, run the generated JAR file:

```bash
java -jar target/inventory-management-system-1.0-SNAPSHOT.jar
```

The application opens a console-based menu where users can select the operations they want to perform.

## 7. Running Tests

To run the project's unit tests:

```bash
./mvnw test
```

On Windows:

```bash
mvnw.cmd test
```

To build the project and run the tests:

```bash
./mvnw clean package
```

## 8. Data Structure Choices

- **LinkedHashMap:** Used in repositories to store entities while maintaining insertion order.
- **Collections and Lists:** Used to manage and process groups of products, suppliers, and stock movements.
- **AtomicInteger:** Used for generating unique identifiers safely.
- **Streams and Lambda Expressions:** Used for filtering, sorting, and generating reports.

## 9. Team Members and Responsibilities

### FATMA TAŞBAŞI

- Contributing to code development.
- Preparing the README documentation.

### RABİA NUR YILDIZ

- Setting up the Maven Wrapper.
- Working on testing.

### ŞEVVAL ÇİÇEK

- Developing the application.
- Creating the GitHub repository.
- Generating the executable JAR file.

## 10. Repository

[Inventory and Stock Management System - GitHub](https://github.com/sevvalcodes/Inventory-Management-System)
