package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.model.Supplier;
import estu.inventory.model.StockMovement;

import java.io.IOException;
import java.nio.file.Path;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    private static final int EXIT_OK = 0;
    private static final int EXIT_ERROR = 1;
    private static final int EXIT_USAGE = 2;

    private static Scanner scanner;

    public static void main(String[] args) {
        int exitCode = run(args);

        if (exitCode != EXIT_OK) {
            System.exit(exitCode);
        }
    }

    /**
     * Runs the program and returns the exit code:
     * 0 = success, 1 = runtime error, 2 = wrong usage.
     * Results go to stdout, errors go to stderr.
     */
    static int run(String[] args) {

        CommandLineOptions options;

        try {
            options = CommandLineOptions.parse(
                    args, System.getenv(CommandLineOptions.ENV_DATA_DIR));
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.err.println();
            System.err.println(CommandLineOptions.usage());
            return EXIT_USAGE;
        }

        if (options.help()) {
            System.out.println(CommandLineOptions.usage());
            return EXIT_OK;
        }

        if (options.version()) {
            System.out.println("Inventory Management System "
                    + CommandLineOptions.VERSION);
            return EXIT_OK;
        }

        scanner = new Scanner(System.in);

        try {
            return runApplication(options.dataDir());
        } catch (IOException e) {
            System.err.println("Could not load inventory data: "
                    + e.getMessage());
            return EXIT_ERROR;
        }
    }

    private static int runApplication(Path dataDirectory) throws IOException {

        InventoryDataManager dataManager =
                new InventoryDataManager(dataDirectory);

        // The auto-save task is stopped automatically when this block ends.
        try (AutoSaveManager autoSaveManager = new AutoSaveManager(dataManager)) {

            ProductService productService =
                    new ProductService(dataManager);

            SupplierService supplierService =
                    new SupplierService(dataManager);

            StockService stockService =
                    new StockService(dataManager);

            ProductSearchService searchService =
                    new ProductSearchService(dataManager);

            ReportService reportService =
                    new ReportService(dataManager);

            boolean running = true;

            while (running) {

                System.out.println("\n===== INVENTORY MANAGEMENT SYSTEM =====");
                System.out.println("1. Product Management");
                System.out.println("2. Supplier Management");
                System.out.println("3. Stock Management");
                System.out.println("4. Search Products");
                System.out.println("5. Reports");
                System.out.println("6. Exit");

                String choice = InputHelper.readString(
                        scanner, "Choose an option: "
                );

                try {
                    switch (choice) {

                        case "1":
                            productMenu(productService);
                            break;

                        case "2":
                            supplierMenu(supplierService);
                            break;

                        case "3":
                            stockMenu(stockService);
                            break;

                        case "4":
                            searchMenu(searchService);
                            break;

                        case "5":
                            reportMenu(reportService);
                            break;

                        case "6":
                            dataManager.saveAll();
                            running = false;
                            System.out.println("Goodbye!");
                            break;

                        default:
                            System.err.println("Invalid option!");
                    }

                } catch (IllegalArgumentException e) {
                    System.err.println("Error: " + e.getMessage());

                } catch (IOException e) {
                    System.err.println("File error: " + e.getMessage());
                }
            }

        } catch (NoSuchElementException e) {
            // The input was closed (Ctrl+Z / Ctrl+D). Data is already saved after every change.
            System.out.println("\nInput closed. Exiting.");
        }

        return EXIT_OK;
    }

    // PRODUCT MENU
    private static void productMenu(ProductService service)
            throws IOException {

        System.out.println("\n--- PRODUCT MANAGEMENT ---");
        System.out.println("1. Add Product");
        System.out.println("2. List Products");
        System.out.println("3. Find Product");
        System.out.println("4. Delete Product");
        System.out.println("5. Update Product");

        String choice = InputHelper.readString(scanner, "Choose: ");

        switch (choice) {

            case "1":
                String name = InputHelper.readString(
                        scanner, "Product name: "
                );

                double price = InputHelper.readDouble(
                        scanner, "Price: "
                );

                int quantity = InputHelper.readInt(
                        scanner, "Quantity: "
                );

                int minimumStock = InputHelper.readInt(
                        scanner, "Minimum stock: "
                );

                int supplierId = InputHelper.readInt(
                        scanner, "Supplier ID: "
                );

                service.addProduct(new Product(
                        0, name, price, quantity,
                        minimumStock, supplierId
                ));

                System.out.println("Product added successfully!");
                break;

            case "2":
                service.getAllProducts().forEach(System.out::println);
                break;

            case "3":
                int findId = InputHelper.readInt(
                        scanner, "Product ID: "
                );

                service.findProductById(findId)
                        .ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Product not found.")
                        );
                break;

            case "4":
                int deleteId = InputHelper.readInt(
                        scanner, "Product ID: "
                );

                service.deleteProduct(deleteId);
                System.out.println("Product deleted!");
                break;

            case "5":
                int updateId = InputHelper.readInt(
                        scanner, "Product ID: "
                );

                Product oldProduct = service.findProductById(updateId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Product not found.")
                        );

                String newName = InputHelper.readString(
                        scanner, "New product name: "
                );

                double newPrice = InputHelper.readDouble(
                        scanner, "New price: "
                );

                int newQuantity = InputHelper.readInt(
                        scanner, "New quantity: "
                );

                int newMinimumStock = InputHelper.readInt(
                        scanner, "New minimum stock: "
                );

                int newSupplierId = InputHelper.readInt(
                        scanner, "New supplier ID: "
                );

                service.updateProduct(new Product(
                        updateId,
                        newName,
                        newPrice,
                        newQuantity,
                        newMinimumStock,
                        newSupplierId
                ));

                System.out.println("Product updated successfully!");
                break;

                default:
                        System.err.println("Invalid option!");
        }
    }

    // SUPPLIER MENU
    private static void supplierMenu(SupplierService service)
            throws IOException {

        System.out.println("\n--- SUPPLIER MANAGEMENT ---");
        System.out.println("1. Add Supplier");
        System.out.println("2. List Suppliers");
        System.out.println("3. Find Supplier");
        System.out.println("4. Delete Supplier");
        System.out.println("5. Update Supplier");

        String choice = InputHelper.readString(scanner, "Choose: ");

        switch (choice) {

            case "1":
                String name = InputHelper.readString(
                        scanner, "Supplier name: "
                );

                String email = InputHelper.readString(
                        scanner, "Email: "
                );

                String phone = InputHelper.readString(
                        scanner, "Phone: "
                );

                service.addSupplier(
                        new Supplier(0, name, email, phone)
                );

                System.out.println("Supplier added successfully!");
                break;

            case "2":
                service.getAllSuppliers().forEach(System.out::println);
                break;

            case "3":
                int findId = InputHelper.readInt(
                        scanner, "Supplier ID: "
                );

                service.findSupplierById(findId)
                        .ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Supplier not found.")
                        );
                break;

            case "4":
                int deleteId = InputHelper.readInt(
                        scanner, "Supplier ID: "
                );

                service.deleteSupplier(deleteId);
                System.out.println("Supplier deleted!");
                break;

            case "5":
                int updateId = InputHelper.readInt(
                        scanner, "Supplier ID: "
                );

                Supplier oldSupplier = service.findSupplierById(updateId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Supplier not found.")
                        );

                String newName = InputHelper.readString(
                        scanner, "New supplier name: "
                );

                String newEmail = InputHelper.readString(
                        scanner, "New email: "
                );

                String newPhone = InputHelper.readString(
                        scanner, "New phone: "
                );

                service.updateSupplier(new Supplier(
                        updateId,
                        newName,
                        newEmail,
                        newPhone
                ));

                System.out.println("Supplier updated successfully!");
                break;

                default:
                        System.err.println("Invalid option!");
        }
    }

    // STOCK MENU
    private static void stockMenu(StockService service)
            throws IOException {

        System.out.println("\n--- STOCK MANAGEMENT ---");
        System.out.println("1. Stock In");
        System.out.println("2. Stock Out");
        System.out.println("3. List Stock Movements");
        System.out.println("4. Low Stock Products");

        String choice = InputHelper.readString(scanner, "Choose: ");

        switch (choice) {

            case "1":
                int inId = InputHelper.readInt(
                        scanner, "Product ID: "
                );

                int inQuantity = InputHelper.readInt(
                        scanner, "Quantity: "
                );

                service.stockIn(inId, inQuantity);
                System.out.println("Stock added successfully!");
                break;

            case "2":
                int outId = InputHelper.readInt(
                        scanner, "Product ID: "
                );

                int outQuantity = InputHelper.readInt(
                        scanner, "Quantity: "
                );

                service.stockOut(outId, outQuantity);
                System.out.println("Stock removed successfully!");
                break;

            case "3":
                for (StockMovement movement : service.getAllMovements()) {
                    System.out.println(movement);
                }
                break;

            case "4":
                service.getLowStockProducts()
                        .forEach(System.out::println);
                break;

            default:
                System.err.println("Invalid option!");
        }
    }

    // SEARCH MENU
    private static void searchMenu(ProductSearchService service) {

        System.out.println("\n--- PRODUCT SEARCH ---");
        System.out.println("1. Search by Name");
        System.out.println("2. Filter by Minimum Price");
        System.out.println("3. Filter by Maximum Price");
        System.out.println("4. Filter by Price Range");
        System.out.println("5. Sort by Price");

        String choice = InputHelper.readString(scanner, "Choose: ");

        switch (choice) {

            case "1":
                String name = InputHelper.readString(
                        scanner, "Product name: "
                );

                service.searchByName(name)
                        .forEach(System.out::println);
                break;

            case "2":
                double min = InputHelper.readDouble(
                        scanner, "Minimum price: "
                );

                service.filterByMinimumPrice(min)
                        .forEach(System.out::println);
                break;

            case "3":
                double max = InputHelper.readDouble(
                        scanner, "Maximum price: "
                );

                service.filterByMaximumPrice(max)
                        .forEach(System.out::println);
                break;

            case "4":
                double lower = InputHelper.readDouble(
                        scanner, "Minimum price: "
                );

                double upper = InputHelper.readDouble(
                        scanner, "Maximum price: "
                );

                service.filterByPriceRange(lower, upper)
                        .forEach(System.out::println);
                break;

            case "5":
                service.sortByPrice()
                        .forEach(System.out::println);
                break;

            default:
                System.err.println("Invalid option!");
        }
    }

    // REPORT MENU
    private static void reportMenu(ReportService service) {

        System.out.println("\n--- REPORTS ---");
        System.out.println("1. Stock Report");
        System.out.println("2. Low Stock Report");
        System.out.println("3. Stock Movement Report");
        System.out.println("4. Export Stock Report to CSV");

        String choice = InputHelper.readString(scanner, "Choose: ");

        switch (choice) {

            case "1":
                service.getStockReport()
                        .forEach(System.out::println);
                break;

            case "2":
                service.getLowStockReport()
                        .forEach(System.out::println);
                break;

            case "3":
                service.getMovementReport()
                        .forEach((type, total) ->
                                System.out.println(type + ": " + total)
                        );
                break;

            case "4":
                try {
                    service.exportStockReport();
                } catch (java.io.IOException e) {
                    System.err.println("Export failed: " + e.getMessage());
                }
                break;

            default:
                System.err.println("Invalid option!");
        }
    }
}
