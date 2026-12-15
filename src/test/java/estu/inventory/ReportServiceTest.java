package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.model.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/*
 * exportStockReport() is not tested here on purpose: it always writes to a
 * "reports" folder relative to the working directory, so a test would
 * overwrite the project's real reports/stock_report.csv.
 */
class ReportServiceTest {

    @TempDir
    Path tempDir;

    private InventoryDataManager dataManager;
    private ProductService productService;
    private StockService stockService;
    private ReportService reportService;

    @BeforeEach
    void setUp() throws IOException {
        dataManager = new InventoryDataManager(tempDir);
        productService = new ProductService(dataManager);
        stockService = new StockService(dataManager);
        reportService = new ReportService(dataManager);

        new SupplierService(dataManager)
                .addSupplier(new Supplier(0, "Acme", "acme@example.com", "5551112233"));
    }

    @Test
    void stockReport_isSortedByName() throws IOException {
        productService.addProduct(new Product(0, "Zebra Toy", 5, 10, 1, 1));
        productService.addProduct(new Product(0, "Apple", 5, 10, 1, 1));
        productService.addProduct(new Product(0, "Mango", 5, 10, 1, 1));

        List<String> names = reportService.getStockReport().stream().map(Product::getName).toList();

        assertEquals(List.of("Apple", "Mango", "Zebra Toy"), names);
    }

    @Test
    void stockReport_emptyWhenNoProducts() {
        assertTrue(reportService.getStockReport().isEmpty());
    }

    @Test
    void lowStockReport_containsOnlyProductsAtOrBelowMinimum() throws IOException {
        productService.addProduct(new Product(0, "Low", 5, 2, 5, 1));     // 2 <= 5
        productService.addProduct(new Product(0, "Equal", 5, 5, 5, 1));   // 5 <= 5
        productService.addProduct(new Product(0, "Healthy", 5, 50, 5, 1));

        List<String> names = reportService.getLowStockReport().stream().map(Product::getName).toList();

        assertEquals(List.of("Low", "Equal"), names);
    }

    @Test
    void movementReport_sumsQuantityPerType() throws IOException {
        productService.addProduct(new Product(0, "Pen", 2.5, 10, 5, 1));
        stockService.stockIn(1, 10);
        stockService.stockIn(1, 5);
        stockService.stockOut(1, 3);

        Map<String, Integer> report = reportService.getMovementReport();

        assertEquals(15, report.get("IN"));
        assertEquals(3, report.get("OUT"));
        assertEquals(2, report.size());
    }

    @Test
    void movementReport_emptyWhenNoMovements() {
        assertTrue(reportService.getMovementReport().isEmpty());
    }

    @Test
    void movementReport_onlyContainsTypesThatHappened() throws IOException {
        productService.addProduct(new Product(0, "Pen", 2.5, 10, 5, 1));
        stockService.stockIn(1, 4);

        Map<String, Integer> report = reportService.getMovementReport();

        assertEquals(4, report.get("IN"));
        assertFalse(report.containsKey("OUT"));
    }
}
