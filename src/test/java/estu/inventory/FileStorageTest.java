package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.model.StockMovement;
import estu.inventory.model.Supplier;
import estu.inventory.storage.FileStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageTest {

    @TempDir
    Path tempDir;

    private FileStorage storage;

    @BeforeEach
    void setUp() {
        storage = new FileStorage(tempDir);
    }

    // ---------- missing files ----------

    @Test
    void load_returnsEmptyListsWhenFilesDoNotExist() throws IOException {
        assertTrue(storage.loadProducts().isEmpty());
        assertTrue(storage.loadSuppliers().isEmpty());
        assertTrue(storage.loadMovements().isEmpty());
    }

    @Test
    void save_createsTheDirectoryIfMissing() throws IOException {
        Path nested = tempDir.resolve("a").resolve("b");
        FileStorage nestedStorage = new FileStorage(nested);

        nestedStorage.saveProducts(List.of(new Product(1, "Pen", 2.5, 10, 5, 1)));

        assertTrue(Files.exists(nested.resolve("products.csv")));
    }

    // ---------- products ----------

    @Test
    void products_roundTrip() throws IOException {
        storage.saveProducts(List.of(
                new Product(1, "Pen", 2.5, 10, 5, 1),
                new Product(2, "Notebook", 12.75, 0, 3, 2)
        ));

        List<Product> loaded = storage.loadProducts();

        assertEquals(2, loaded.size());
        Product p = loaded.get(1);
        assertEquals(2, p.getProductId());
        assertEquals("Notebook", p.getName());
        assertEquals(12.75, p.getPrice());
        assertEquals(0, p.getQuantity());
        assertEquals(3, p.getMinimumStock());
        assertEquals(2, p.getSupplierId());
    }

    @Test
    void products_nameWithCommaAndQuotesSurvivesRoundTrip() throws IOException {
        String tricky = "Pen, \"blue\" edition";
        storage.saveProducts(List.of(new Product(1, tricky, 2.5, 10, 5, 1)));

        assertEquals(tricky, storage.loadProducts().get(0).getName());
    }

    @Test
    void products_turkishCharactersSurviveRoundTrip() throws IOException {
        storage.saveProducts(List.of(new Product(1, "Şeker çuvalı", 2.5, 10, 5, 1)));

        assertEquals("Şeker çuvalı", storage.loadProducts().get(0).getName());
    }

    @Test
    void products_badLinesAreSkipped() throws IOException {
        String content = String.join("\n",
                "1,\"Pen\",2.5,10,5,1",
                "this is not a record",          // wrong number of columns
                "2,\"Cup\",abc,1,1,1",           // price is not a number
                "",                              // blank line
                "3,\"Bag\",9.0,2,1,1") + "\n";
        Files.writeString(tempDir.resolve("products.csv"), content);

        List<Product> loaded = storage.loadProducts();

        assertEquals(2, loaded.size());
        assertEquals("Pen", loaded.get(0).getName());
        assertEquals("Bag", loaded.get(1).getName());
    }

    @Test
    void saveProducts_overwritesOldContentAndLeavesNoTempFile() throws IOException {
        storage.saveProducts(List.of(new Product(1, "Old", 1, 1, 1, 1)));
        storage.saveProducts(List.of(new Product(2, "New", 1, 1, 1, 1)));

        List<Product> loaded = storage.loadProducts();
        assertEquals(1, loaded.size());
        assertEquals("New", loaded.get(0).getName());
        assertFalse(Files.exists(tempDir.resolve("products.csv.tmp")));
    }

    // ---------- suppliers ----------

    @Test
    void suppliers_roundTrip() throws IOException {
        storage.saveSuppliers(List.of(
                new Supplier(1, "Acme, Inc.", "acme@example.com", "5551112233")
        ));

        Supplier s = storage.loadSuppliers().get(0);

        assertEquals(1, s.getSupplierId());
        assertEquals("Acme, Inc.", s.getName());
        assertEquals("acme@example.com", s.getEmail());
        assertEquals("5551112233", s.getPhone());
    }

    @Test
    void suppliers_badLinesAreSkipped() throws IOException {
        String content = String.join("\n",
                "1,\"Acme\",\"a@a.com\",\"123\"",
                "x,\"Bad id\",\"b@b.com\",\"456\"",   // ID is not a number
                "2,\"Only three\",\"c@c.com\"") + "\n"; // wrong column count
        Files.writeString(tempDir.resolve("suppliers.csv"), content);

        List<Supplier> loaded = storage.loadSuppliers();

        assertEquals(1, loaded.size());
        assertEquals("Acme", loaded.get(0).getName());
    }

    // ---------- movements ----------

    @Test
    void movements_roundTrip() throws IOException {
        LocalDateTime date = LocalDateTime.of(2026, 12, 15, 21, 55, 43);
        storage.saveMovements(List.of(new StockMovement(1, 7, "IN", 12, date)));

        StockMovement m = storage.loadMovements().get(0);

        assertEquals(1, m.getMovementId());
        assertEquals(7, m.getProductId());
        assertEquals("IN", m.getMovementType());
        assertEquals(12, m.getQuantity());
        assertEquals(date, m.getDate());
    }

    @Test
    void movements_badDateIsSkipped() throws IOException {
        String content = String.join("\n",
                "1,1,\"IN\",5,\"2026-12-15T10:00:00\"",
                "2,1,\"OUT\",2,\"not a date\"") + "\n";
        Files.writeString(tempDir.resolve("movements.csv"), content);

        List<StockMovement> loaded = storage.loadMovements();

        assertEquals(1, loaded.size());
        assertEquals(1, loaded.get(0).getMovementId());
    }
}
