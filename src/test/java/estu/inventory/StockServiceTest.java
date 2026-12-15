package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.model.StockMovement;
import estu.inventory.model.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StockServiceTest {

    @TempDir
    Path tempDir;

    private InventoryDataManager dataManager;
    private ProductService productService;
    private StockService stockService;

    @BeforeEach
    void setUp() throws IOException {
        dataManager = new InventoryDataManager(tempDir);
        productService = new ProductService(dataManager);
        stockService = new StockService(dataManager);

        new SupplierService(dataManager)
                .addSupplier(new Supplier(0, "Acme", "acme@example.com", "5551112233"));
        // Product 1: quantity 10, minimum stock 5
        productService.addProduct(new Product(0, "Pen", 2.5, 10, 5, 1));
    }

    private int quantityOfProduct1() {
        return productService.findProductById(1).orElseThrow().getQuantity();
    }

    // ---------- stockIn ----------

    @Test
    void stockIn_increasesQuantity() throws IOException {
        stockService.stockIn(1, 5);

        assertEquals(15, quantityOfProduct1());
    }

    @Test
    void stockIn_recordsAnInMovement() throws IOException {
        stockService.stockIn(1, 5);

        List<StockMovement> movements = stockService.getAllMovements();
        assertEquals(1, movements.size());
        StockMovement m = movements.get(0);
        assertEquals(1, m.getMovementId());
        assertEquals(1, m.getProductId());
        assertEquals("IN", m.getMovementType());
        assertEquals(5, m.getQuantity());
        assertNotNull(m.getDate());
    }

    @Test
    void stockIn_zeroQuantityThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> stockService.stockIn(1, 0));
        assertEquals("Quantity must be greater than zero.", ex.getMessage());
    }

    @Test
    void stockIn_negativeQuantityThrowsAndChangesNothing() {
        assertThrows(IllegalArgumentException.class, () -> stockService.stockIn(1, -3));

        assertEquals(10, quantityOfProduct1());
        assertTrue(stockService.getAllMovements().isEmpty());
    }

    @Test
    void stockIn_unknownProductThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> stockService.stockIn(99, 5));
        assertEquals("Product not found.", ex.getMessage());
    }

    // ---------- stockOut ----------

    @Test
    void stockOut_decreasesQuantity() throws IOException {
        stockService.stockOut(1, 4);

        assertEquals(6, quantityOfProduct1());
    }

    @Test
    void stockOut_recordsAnOutMovement() throws IOException {
        stockService.stockOut(1, 4);

        StockMovement m = stockService.getAllMovements().get(0);
        assertEquals("OUT", m.getMovementType());
        assertEquals(4, m.getQuantity());
        assertEquals(1, m.getProductId());
    }

    @Test
    void stockOut_canTakeExactlyAllStock() throws IOException {
        stockService.stockOut(1, 10);

        assertEquals(0, quantityOfProduct1());
    }

    @Test
    void stockOut_moreThanAvailableThrowsAndChangesNothing() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> stockService.stockOut(1, 11));
        assertEquals("Not enough stock available.", ex.getMessage());

        assertEquals(10, quantityOfProduct1());
        assertTrue(stockService.getAllMovements().isEmpty());
    }

    @Test
    void stockOut_zeroOrNegativeQuantityThrows() {
        assertThrows(IllegalArgumentException.class, () -> stockService.stockOut(1, 0));
        assertThrows(IllegalArgumentException.class, () -> stockService.stockOut(1, -1));
    }

    @Test
    void stockOut_unknownProductThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> stockService.stockOut(99, 1));
        assertEquals("Product not found.", ex.getMessage());
    }

    // ---------- movements & persistence ----------

    @Test
    void movementIdsIncreaseAndOrderIsKept() throws IOException {
        stockService.stockIn(1, 5);
        stockService.stockOut(1, 2);
        stockService.stockIn(1, 1);

        List<StockMovement> movements = stockService.getAllMovements();
        assertEquals(3, movements.size());
        assertEquals(1, movements.get(0).getMovementId());
        assertEquals(2, movements.get(1).getMovementId());
        assertEquals(3, movements.get(2).getMovementId());
        assertEquals("OUT", movements.get(1).getMovementType());
    }

    @Test
    void stockChangesAreSavedToDisk() throws IOException {
        stockService.stockIn(1, 5);

        InventoryDataManager reloaded = new InventoryDataManager(tempDir);
        assertEquals(15, reloaded.getProductRepository().findById(1).orElseThrow().getQuantity());
        assertEquals(1, reloaded.getMovementRepository().findAll().size());
    }

    // ---------- low stock ----------

    @Test
    void lowStock_emptyWhenQuantityIsAboveMinimum() {
        assertTrue(stockService.getLowStockProducts().isEmpty());
    }

    @Test
    void lowStock_includesProductExactlyAtMinimum() throws IOException {
        stockService.stockOut(1, 5); // quantity 5 == minimum 5

        List<Product> low = stockService.getLowStockProducts();
        assertEquals(1, low.size());
        assertEquals(1, low.get(0).getProductId());
    }

    @Test
    void lowStock_includesProductBelowMinimumButNotHealthyOnes() throws IOException {
        productService.addProduct(new Product(0, "Notebook", 8.0, 100, 10, 1)); // product 2, healthy
        stockService.stockOut(1, 8); // product 1 -> quantity 2, below minimum 5

        List<Product> low = stockService.getLowStockProducts();
        assertEquals(1, low.size());
        assertEquals("Pen", low.get(0).getName());
    }
}
