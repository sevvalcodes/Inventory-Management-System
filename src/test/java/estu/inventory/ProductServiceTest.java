package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.model.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    @TempDir
    Path tempDir;

    private InventoryDataManager dataManager;
    private ProductService productService;

    @BeforeEach
    void setUp() throws IOException {
        dataManager = new InventoryDataManager(tempDir);
        productService = new ProductService(dataManager);
        // Every product needs an existing supplier. This one gets ID 1.
        new SupplierService(dataManager)
                .addSupplier(new Supplier(0, "Acme", "acme@example.com", "5551112233"));
    }

    private Product newProduct(String name, double price, int qty, int min, int supplierId) {
        return new Product(0, name, price, qty, min, supplierId);
    }

    // ---------- addProduct ----------

    @Test
    void addProduct_assignsGeneratedId() throws IOException {
        productService.addProduct(newProduct("Pen", 2.5, 10, 5, 1));

        assertEquals(1, productService.getAllProducts().size());
        Product saved = productService.getAllProducts().get(0);
        assertEquals(1, saved.getProductId());
        assertEquals("Pen", saved.getName());
        assertEquals(2.5, saved.getPrice());
        assertEquals(10, saved.getQuantity());
        assertEquals(5, saved.getMinimumStock());
        assertEquals(1, saved.getSupplierId());
    }

    @Test
    void addProduct_secondProductGetsNextId() throws IOException {
        productService.addProduct(newProduct("Pen", 2.5, 10, 5, 1));
        productService.addProduct(newProduct("Pencil", 1.0, 10, 5, 1));

        assertEquals(2, productService.getAllProducts().get(1).getProductId());
    }

    @Test
    void addProduct_blankNameThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.addProduct(newProduct("   ", 2.5, 10, 5, 1)));
        assertEquals("Product name cannot be empty.", ex.getMessage());
        assertTrue(productService.getAllProducts().isEmpty());
    }

    @Test
    void addProduct_nullNameThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> productService.addProduct(newProduct(null, 2.5, 10, 5, 1)));
    }

    @Test
    void addProduct_zeroPriceThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.addProduct(newProduct("Pen", 0, 10, 5, 1)));
        assertEquals("Invalid product information.", ex.getMessage());
    }

    @Test
    void addProduct_negativePriceThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> productService.addProduct(newProduct("Pen", -1, 10, 5, 1)));
    }

    @Test
    void addProduct_negativeQuantityThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> productService.addProduct(newProduct("Pen", 2.5, -1, 5, 1)));
    }

    @Test
    void addProduct_negativeMinimumStockThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> productService.addProduct(newProduct("Pen", 2.5, 10, -1, 1)));
    }

    @Test
    void addProduct_zeroQuantityAndMinimumStockAreAllowed() throws IOException {
        productService.addProduct(newProduct("Pen", 2.5, 0, 0, 1));
        assertEquals(1, productService.getAllProducts().size());
    }

    @Test
    void addProduct_unknownSupplierThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.addProduct(newProduct("Pen", 2.5, 10, 5, 99)));
        assertEquals("Supplier does not exist.", ex.getMessage());
        assertTrue(productService.getAllProducts().isEmpty());
    }

    @Test
    void addProduct_isSavedToDisk() throws IOException {
        productService.addProduct(newProduct("Pen", 2.5, 10, 5, 1));

        InventoryDataManager reloaded = new InventoryDataManager(tempDir);
        assertEquals(1, reloaded.getProductRepository().findAll().size());
        assertEquals("Pen", reloaded.getProductRepository().findById(1).orElseThrow().getName());
    }

    // ---------- findProductById ----------

    @Test
    void findProductById_returnsExistingProduct() throws IOException {
        productService.addProduct(newProduct("Pen", 2.5, 10, 5, 1));

        assertTrue(productService.findProductById(1).isPresent());
        assertEquals("Pen", productService.findProductById(1).get().getName());
    }

    @Test
    void findProductById_returnsEmptyWhenMissing() {
        assertTrue(productService.findProductById(42).isEmpty());
    }

    // ---------- updateProduct ----------

    @Test
    void updateProduct_changesTheStoredValues() throws IOException {
        productService.addProduct(newProduct("Pen", 2.5, 10, 5, 1));

        productService.updateProduct(new Product(1, "Gel Pen", 3.0, 20, 4, 1));

        Product updated = productService.findProductById(1).orElseThrow();
        assertEquals("Gel Pen", updated.getName());
        assertEquals(3.0, updated.getPrice());
        assertEquals(20, updated.getQuantity());
        assertEquals(4, updated.getMinimumStock());
    }

    @Test
    void updateProduct_unknownProductThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.updateProduct(new Product(99, "Pen", 2.5, 10, 5, 1)));
        assertEquals("Product not found.", ex.getMessage());
    }

    @Test
    void updateProduct_blankNameThrowsAndKeepsOldValues() throws IOException {
        productService.addProduct(newProduct("Pen", 2.5, 10, 5, 1));

        assertThrows(IllegalArgumentException.class,
                () -> productService.updateProduct(new Product(1, " ", 2.5, 10, 5, 1)));

        assertEquals("Pen", productService.findProductById(1).orElseThrow().getName());
    }

    @Test
    void updateProduct_invalidPriceThrows() throws IOException {
        productService.addProduct(newProduct("Pen", 2.5, 10, 5, 1));

        assertThrows(IllegalArgumentException.class,
                () -> productService.updateProduct(new Product(1, "Pen", 0, 10, 5, 1)));
    }

    @Test
    void updateProduct_unknownSupplierThrows() throws IOException {
        productService.addProduct(newProduct("Pen", 2.5, 10, 5, 1));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.updateProduct(new Product(1, "Pen", 2.5, 10, 5, 99)));
        assertEquals("Supplier does not exist.", ex.getMessage());
    }

    // ---------- deleteProduct ----------

    @Test
    void deleteProduct_removesTheProduct() throws IOException {
        productService.addProduct(newProduct("Pen", 2.5, 10, 5, 1));

        productService.deleteProduct(1);

        assertTrue(productService.getAllProducts().isEmpty());
        assertTrue(productService.findProductById(1).isEmpty());
    }

    @Test
    void deleteProduct_unknownProductThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.deleteProduct(99));
        assertEquals("Product not found.", ex.getMessage());
    }

    @Test
    void deleteProduct_isSavedToDisk() throws IOException {
        productService.addProduct(newProduct("Pen", 2.5, 10, 5, 1));
        productService.deleteProduct(1);

        InventoryDataManager reloaded = new InventoryDataManager(tempDir);
        assertTrue(reloaded.getProductRepository().findAll().isEmpty());
    }
}
