package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.model.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductSearchServiceTest {

    @TempDir
    Path tempDir;

    private ProductSearchService searchService;

    @BeforeEach
    void setUp() throws IOException {
        InventoryDataManager dataManager = new InventoryDataManager(tempDir);
        new SupplierService(dataManager)
                .addSupplier(new Supplier(0, "Acme", "acme@example.com", "5551112233"));

        ProductService productService = new ProductService(dataManager);
        productService.addProduct(new Product(0, "Apple", 3.0, 10, 2, 1));
        productService.addProduct(new Product(0, "Banana", 1.5, 10, 2, 1));
        productService.addProduct(new Product(0, "Cherry", 10.0, 10, 2, 1));
        productService.addProduct(new Product(0, "Apple Juice", 5.0, 10, 2, 1));

        searchService = new ProductSearchService(dataManager);
    }

    private List<String> names(List<Product> products) {
        return products.stream().map(Product::getName).toList();
    }

    // ---------- searchByName ----------

    @Test
    void searchByName_isCaseInsensitiveAndMatchesPartOfName() {
        List<Product> result = searchService.searchByName("APPLE");

        assertEquals(List.of("Apple", "Apple Juice"), names(result));
    }

    @Test
    void searchByName_matchesInsideTheName() {
        assertEquals(List.of("Banana"), names(searchService.searchByName("nan")));
    }

    @Test
    void searchByName_noMatchReturnsEmptyList() {
        assertTrue(searchService.searchByName("zzz").isEmpty());
    }

    // ---------- price filters ----------

    @Test
    void filterByMinimumPrice_isInclusive() {
        List<Product> result = searchService.filterByMinimumPrice(5.0);

        assertEquals(List.of("Cherry", "Apple Juice"), names(result));
    }

    @Test
    void filterByMaximumPrice_isInclusive() {
        List<Product> result = searchService.filterByMaximumPrice(3.0);

        assertEquals(List.of("Apple", "Banana"), names(result));
    }

    @Test
    void filterByPriceRange_isInclusiveOnBothEnds() {
        List<Product> result = searchService.filterByPriceRange(3.0, 5.0);

        assertEquals(List.of("Apple", "Apple Juice"), names(result));
    }

    @Test
    void filterByPriceRange_sameMinAndMaxIsAllowed() {
        assertEquals(List.of("Banana"), names(searchService.filterByPriceRange(1.5, 1.5)));
    }

    @Test
    void filterByPriceRange_noMatchReturnsEmptyList() {
        assertTrue(searchService.filterByPriceRange(6.0, 9.0).isEmpty());
    }

    @Test
    void filterByPriceRange_maxBelowMinThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> searchService.filterByPriceRange(10, 5));
        assertEquals("Invalid price range.", ex.getMessage());
    }

    @Test
    void filterByPriceRange_negativeMinThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> searchService.filterByPriceRange(-1, 5));
    }

    // ---------- sort ----------

    @Test
    void sortByPrice_isAscending() {
        List<Product> sorted = searchService.sortByPrice();

        assertEquals(List.of("Banana", "Apple", "Apple Juice", "Cherry"), names(sorted));
    }
}
