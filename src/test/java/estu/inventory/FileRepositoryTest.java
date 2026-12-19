package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.repository.FileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FileRepositoryTest {

    private FileRepository<Product, Integer> repository;

    @BeforeEach
    void setUp() {
        repository = new FileRepository<>();
    }

    private Product product(int id, String name) {
        return new Product(id, name, 1.0, 1, 1, 1);
    }

    @Test
    void save_thenFindById() {
        repository.save(product(1, "Pen"));

        Optional<Product> found = repository.findById(1);
        assertTrue(found.isPresent());
        assertEquals("Pen", found.get().getName());
    }

    @Test
    void findById_missingReturnsEmpty() {
        assertTrue(repository.findById(5).isEmpty());
    }

    @Test
    void findAll_returnsAllSavedEntities() {
        repository.save(product(3, "C"));
        repository.save(product(1, "A"));
        repository.save(product(2, "B"));

        List<Integer> ids = repository.findAll().stream()
                .map(Product::getProductId)
                .sorted()
                .toList();

        assertEquals(List.of(1, 2, 3), ids);
    }

    @Test
    void findAll_returnsAnUnmodifiableCopy() {
        repository.save(product(1, "Pen"));

        List<Product> all = repository.findAll();

        assertThrows(UnsupportedOperationException.class, () -> all.add(product(2, "X")));
    }

    @Test
    void save_withSameIdReplacesTheOldEntity() {
        repository.save(product(1, "Old"));
        repository.save(product(1, "New"));

        assertEquals(1, repository.findAll().size());
        assertEquals("New", repository.findById(1).orElseThrow().getName());
    }

    @Test
    void update_replacesExistingEntity() {
        repository.save(product(1, "Old"));

        repository.update(product(1, "New"));

        assertEquals("New", repository.findById(1).orElseThrow().getName());
    }

    @Test
    void update_doesNothingWhenIdDoesNotExist() {
        repository.update(product(1, "Ghost"));

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteById_removesEntity() {
        repository.save(product(1, "Pen"));

        repository.deleteById(1);

        assertTrue(repository.findById(1).isEmpty());
    }

    @Test
    void deleteById_missingIdDoesNotThrow() {
        assertDoesNotThrow(() -> repository.deleteById(42));
    }
}
