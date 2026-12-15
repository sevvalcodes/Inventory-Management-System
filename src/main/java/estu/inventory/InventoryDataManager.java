package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.model.Supplier;
import estu.inventory.model.StockMovement;
import estu.inventory.repository.FileRepository;
import estu.inventory.storage.FileStorage;
import java.util.concurrent.atomic.AtomicInteger;

import java.io.IOException;
import java.nio.file.Path;

public class InventoryDataManager {

    private final FileStorage storage;

    private final FileRepository<Product, Integer> productRepository;
    private final FileRepository<Supplier, Integer> supplierRepository;
    private final FileRepository<StockMovement, Integer> movementRepository;
    private final AtomicInteger productIdCounter = new AtomicInteger(1);
    private final AtomicInteger supplierIdCounter = new AtomicInteger(1);
    private final AtomicInteger movementIdCounter = new AtomicInteger(1);

    public InventoryDataManager(Path dataDirectory) throws IOException {

        storage = new FileStorage(dataDirectory);

        productRepository = new FileRepository<>();
        supplierRepository = new FileRepository<>();
        movementRepository = new FileRepository<>();

        loadData();
    }

    private void loadData() throws IOException {

        for (Product product : storage.loadProducts()) {
            productRepository.save(product);
            productIdCounter.updateAndGet(
                    current -> Math.max(current, product.getId() + 1)
            );
        }

        for (Supplier supplier : storage.loadSuppliers()) {
            supplierRepository.save(supplier);
            supplierIdCounter.updateAndGet(
                    current -> Math.max(current, supplier.getId() + 1)
            );
        }

        for (StockMovement movement : storage.loadMovements()) {
            movementRepository.save(movement);
            movementIdCounter.updateAndGet(
                    current -> Math.max(current, movement.getId() + 1)
            );
        }
    }

    public void saveAll() throws IOException {

        storage.saveProducts(productRepository.findAll());
        storage.saveSuppliers(supplierRepository.findAll());
        storage.saveMovements(movementRepository.findAll());
    }

    public FileRepository<Product, Integer> getProductRepository() {
        return productRepository;
    }

    public FileRepository<Supplier, Integer> getSupplierRepository() {
        return supplierRepository;
    }

    public FileRepository<StockMovement, Integer> getMovementRepository() {
        return movementRepository;
    }
    public int nextProductId() {
        return productIdCounter.getAndIncrement();
    }

    public int nextSupplierId() {
        return supplierIdCounter.getAndIncrement();
    }

    public int nextMovementId() {
        return movementIdCounter.getAndIncrement();
    }
}
