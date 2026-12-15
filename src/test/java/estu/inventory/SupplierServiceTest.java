package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.model.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SupplierServiceTest {

    @TempDir
    Path tempDir;

    private InventoryDataManager dataManager;
    private SupplierService supplierService;

    @BeforeEach
    void setUp() throws IOException {
        dataManager = new InventoryDataManager(tempDir);
        supplierService = new SupplierService(dataManager);
    }

    private Supplier newSupplier(String name) {
        return new Supplier(0, name, "mail@example.com", "5550001122");
    }

    @Test
    void addSupplier_assignsGeneratedId() throws IOException {
        supplierService.addSupplier(newSupplier("Acme"));

        assertEquals(1, supplierService.getAllSuppliers().size());
        Supplier saved = supplierService.getAllSuppliers().get(0);
        assertEquals(1, saved.getSupplierId());
        assertEquals("Acme", saved.getName());
        assertEquals("mail@example.com", saved.getEmail());
        assertEquals("5550001122", saved.getPhone());
    }

    @Test
    void addSupplier_idsIncrease() throws IOException {
        supplierService.addSupplier(newSupplier("Acme"));
        supplierService.addSupplier(newSupplier("Globex"));

        assertEquals(2, supplierService.getAllSuppliers().get(1).getSupplierId());
    }

    @Test
    void addSupplier_blankNameThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> supplierService.addSupplier(newSupplier("  ")));
        assertEquals("Supplier name cannot be empty.", ex.getMessage());
        assertTrue(supplierService.getAllSuppliers().isEmpty());
    }

    @Test
    void addSupplier_nullNameThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> supplierService.addSupplier(newSupplier(null)));
    }

    @Test
    void addSupplier_isSavedToDisk() throws IOException {
        supplierService.addSupplier(newSupplier("Acme"));

        InventoryDataManager reloaded = new InventoryDataManager(tempDir);
        assertEquals("Acme", reloaded.getSupplierRepository().findById(1).orElseThrow().getName());
    }

    @Test
    void findSupplierById_foundAndMissing() throws IOException {
        supplierService.addSupplier(newSupplier("Acme"));

        assertTrue(supplierService.findSupplierById(1).isPresent());
        assertTrue(supplierService.findSupplierById(5).isEmpty());
    }

    @Test
    void updateSupplier_changesValues() throws IOException {
        supplierService.addSupplier(newSupplier("Acme"));

        supplierService.updateSupplier(new Supplier(1, "Acme Ltd", "new@example.com", "111"));

        Supplier updated = supplierService.findSupplierById(1).orElseThrow();
        assertEquals("Acme Ltd", updated.getName());
        assertEquals("new@example.com", updated.getEmail());
        assertEquals("111", updated.getPhone());
    }

    @Test
    void updateSupplier_unknownSupplierThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> supplierService.updateSupplier(new Supplier(9, "X", "x@x.com", "1")));
        assertEquals("Supplier not found.", ex.getMessage());
    }

    @Test
    void updateSupplier_blankNameThrows() throws IOException {
        supplierService.addSupplier(newSupplier("Acme"));

        assertThrows(IllegalArgumentException.class,
                () -> supplierService.updateSupplier(new Supplier(1, " ", "x@x.com", "1")));
        assertEquals("Acme", supplierService.findSupplierById(1).orElseThrow().getName());
    }

    @Test
    void deleteSupplier_removesSupplier() throws IOException {
        supplierService.addSupplier(newSupplier("Acme"));

        supplierService.deleteSupplier(1);

        assertTrue(supplierService.getAllSuppliers().isEmpty());
    }

    @Test
    void deleteSupplier_unknownSupplierThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> supplierService.deleteSupplier(9));
        assertEquals("Supplier not found.", ex.getMessage());
    }

    @Test
    void deleteSupplier_withProductsThrowsAndKeepsSupplier() throws IOException {
        supplierService.addSupplier(newSupplier("Acme"));
        new ProductService(dataManager).addProduct(new Product(0, "Pen", 2.5, 10, 5, 1));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> supplierService.deleteSupplier(1));
        assertEquals("Cannot delete supplier because it has registered products.", ex.getMessage());
        assertEquals(1, supplierService.getAllSuppliers().size());
    }

    @Test
    void deleteSupplier_worksAfterItsProductsAreDeleted() throws IOException {
        supplierService.addSupplier(newSupplier("Acme"));
        ProductService productService = new ProductService(dataManager);
        productService.addProduct(new Product(0, "Pen", 2.5, 10, 5, 1));
        productService.deleteProduct(1);

        supplierService.deleteSupplier(1);

        assertTrue(supplierService.getAllSuppliers().isEmpty());
    }

    @Test
    void deleteSupplier_onlyBlockedByItsOwnProducts() throws IOException {
        supplierService.addSupplier(newSupplier("Acme"));   // ID 1, has a product
        supplierService.addSupplier(newSupplier("Globex")); // ID 2, no products
        new ProductService(dataManager).addProduct(new Product(0, "Pen", 2.5, 10, 5, 1));

        supplierService.deleteSupplier(2);

        assertEquals(1, supplierService.getAllSuppliers().size());
        assertEquals("Acme", supplierService.getAllSuppliers().get(0).getName());
    }
}
