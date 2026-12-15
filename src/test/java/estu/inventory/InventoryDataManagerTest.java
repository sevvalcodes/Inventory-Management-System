package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.model.StockMovement;
import estu.inventory.model.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class InventoryDataManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void emptyDirectory_startsWithNoDataAndIdsStartAtOne() throws IOException {
        InventoryDataManager dm = new InventoryDataManager(tempDir);

        assertTrue(dm.getProductRepository().findAll().isEmpty());
        assertTrue(dm.getSupplierRepository().findAll().isEmpty());
        assertTrue(dm.getMovementRepository().findAll().isEmpty());
        assertEquals(1, dm.nextProductId());
        assertEquals(1, dm.nextSupplierId());
        assertEquals(1, dm.nextMovementId());
    }

    @Test
    void directoryThatDoesNotExistYet_isTreatedAsEmpty() throws IOException {
        InventoryDataManager dm = new InventoryDataManager(tempDir.resolve("missing"));

        assertTrue(dm.getProductRepository().findAll().isEmpty());
    }

    @Test
    void nextIds_incrementAndAreIndependentPerType() throws IOException {
        InventoryDataManager dm = new InventoryDataManager(tempDir);

        assertEquals(1, dm.nextProductId());
        assertEquals(2, dm.nextProductId());
        assertEquals(1, dm.nextSupplierId());
        assertEquals(1, dm.nextMovementId());
    }

    @Test
    void loadingExistingData_continuesIdsAfterTheHighestOne() throws IOException {
        Files.writeString(tempDir.resolve("products.csv"), "5,\"Pen\",2.5,10,5,1\n");
        Files.writeString(tempDir.resolve("suppliers.csv"), "3,\"Acme\",\"a@a.com\",\"123\"\n");
        Files.writeString(tempDir.resolve("movements.csv"), "7,5,\"IN\",3,\"2026-12-15T10:00\"\n");

        InventoryDataManager dm = new InventoryDataManager(tempDir);

        assertEquals(6, dm.nextProductId());
        assertEquals(4, dm.nextSupplierId());
        assertEquals(8, dm.nextMovementId());
    }

    @Test
    void saveAll_thenReload_keepsEverything() throws IOException {
        InventoryDataManager dm = new InventoryDataManager(tempDir);
        dm.getSupplierRepository().save(new Supplier(1, "Acme", "a@a.com", "123"));
        dm.getProductRepository().save(new Product(1, "Pen", 2.5, 10, 5, 1));
        dm.getMovementRepository().save(
                new StockMovement(1, 1, "IN", 10, LocalDateTime.of(2026, 12, 15, 10, 0)));

        dm.saveAll();
        InventoryDataManager reloaded = new InventoryDataManager(tempDir);

        assertEquals("Acme", reloaded.getSupplierRepository().findById(1).orElseThrow().getName());
        assertEquals("Pen", reloaded.getProductRepository().findById(1).orElseThrow().getName());
        assertEquals(10, reloaded.getMovementRepository().findById(1).orElseThrow().getQuantity());
    }
}
