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
│   │               ├── CommandLineOptions.java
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

A prebuilt JAR is available on the [Releases](https://github.com/sevvalcodes/Inventory-Management-System/releases) page. It is not stored in the repository; build it yourself with `./mvnw clean package`.

### Command-Line Options

| Option | Description |
|:--|:--|
| `-h`, `--help` | Show usage information and exit. |
| `--version` | Show the program version and exit. |
| `--data-dir <folder>` or `--data-dir=<folder>` | Folder where the CSV data files are stored. |

The data folder is chosen in this order: the `--data-dir` option, then the `INVENTORY_DATA_DIR` environment variable, then the default folder `data`.

Exit codes: `0` success, `1` runtime error (for example, the data cannot be loaded), `2` wrong usage (for example, an unknown option). Results are written to standard output and errors to standard error.

```bash
java -jar target/inventory-management-system-1.0-SNAPSHOT.jar --version
java -jar target/inventory-management-system-1.0-SNAPSHOT.jar --data-dir ./mydata
```

### Example Session

The text after each prompt is typed by the user. The main menu is shortened after its first appearance.

```text
===== INVENTORY MANAGEMENT SYSTEM =====
1. Product Management
2. Supplier Management
3. Stock Management
4. Search Products
5. Reports
6. Exit
Choose an option: 2

--- SUPPLIER MANAGEMENT ---
1. Add Supplier
2. List Suppliers
3. Find Supplier
4. Delete Supplier
5. Update Supplier
Choose: 1
Supplier name: Acme Ltd
Email: acme@example.com
Phone: 555-0100
Supplier added successfully!

[main menu is shown again]
Choose an option: 1

--- PRODUCT MANAGEMENT ---
1. Add Product
2. List Products
3. Find Product
4. Delete Product
5. Update Product
Choose: 1
Product name: Notebook
Price: 25.5
Quantity: 10
Minimum stock: 5
Supplier ID: 1
Product added successfully!

[main menu is shown again]
Choose an option: 3

--- STOCK MANAGEMENT ---
1. Stock In
2. Stock Out
3. List Stock Movements
4. Low Stock Products
Choose: 2
Product ID: 1
Quantity: 8
Stock removed successfully!

[main menu is shown again]
Choose an option: 3

--- STOCK MANAGEMENT ---
1. Stock In
2. Stock Out
3. List Stock Movements
4. Low Stock Products
Choose: 2
Product ID: 1
Quantity: 5
Error: Not enough stock available.

[main menu is shown again]
Choose an option: 5

--- REPORTS ---
1. Stock Report
2. Low Stock Report
3. Stock Movement Report
4. Export Stock Report to CSV
Choose: 2
Product ID: 1, Name: Notebook, Price: 25.5, Quantity: 2, Minimum Stock: 5, Supplier ID: 1

[main menu is shown again]
Choose an option: 5

--- REPORTS ---
1. Stock Report
2. Low Stock Report
3. Stock Movement Report
4. Export Stock Report to CSV
Choose: 3
OUT: 8

[main menu is shown again]
Choose an option: 6
Goodbye!
```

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

- **ConcurrentHashMap:** Used in repositories to store entities. The auto-save thread and the menu share the data, so the map must be thread-safe.
- **Collections and Lists:** Used to manage and process groups of products, suppliers, and stock movements.
- **AtomicInteger:** Used for generating unique identifiers safely.
- **Streams and Lambda Expressions:** Used for filtering, sorting, and generating reports.

## 9. Team Members and Responsibilities

### FATMA TAŞBAŞI

- Preparing the README documentation.
- Making the repositories thread-safe (ConcurrentHashMap) and updating the related test.
- Making the Maven Wrapper executable and removing the outdated JAR from the repository.
- Managing pull requests and the v1.0.0 release.

### RABİA NUR YILDIZ

- Setting up the Maven Wrapper.
- Writing the JUnit tests.
- Adding the command-line options (--help, --version, --data-dir) and exit codes.

### ŞEVVAL ÇİÇEK

- Developing the application.
- Creating the GitHub repository.
- Generating the executable JAR file.

## 10. Repository

[Inventory and Stock Management System - GitHub](https://github.com/sevvalcodes/Inventory-Management-System)

