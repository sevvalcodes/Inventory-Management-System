package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.model.StockMovement;
import estu.inventory.repository.FileRepository;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

public class StockService {

    private final InventoryDataManager dataManager;
    private final FileRepository<Product, Integer> productRepository;
    private final FileRepository<StockMovement, Integer> movementRepository;

    public StockService(InventoryDataManager dataManager) {
        this.dataManager = dataManager;
        this.productRepository = dataManager.getProductRepository();
        this.movementRepository = dataManager.getMovementRepository();
    }

    // Stock entry
    public void stockIn(int productId, int quantity) throws IOException {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found.")
                );

        product.setQuantity(product.getQuantity() + quantity);

        StockMovement movement = new StockMovement(
                dataManager.nextMovementId(),
                productId,
                "IN",
                quantity,
                LocalDateTime.now()
        );

        movementRepository.save(movement);
        productRepository.update(product);

        dataManager.saveAll();
    }

    // Stock output
    public void stockOut(int productId, int quantity) throws IOException {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found.")
                );

        if (product.getQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Not enough stock available."
            );
        }

        product.setQuantity(product.getQuantity() - quantity);

        StockMovement movement = new StockMovement(
                dataManager.nextMovementId(),
                productId,
                "OUT",
                quantity,
                LocalDateTime.now()
        );

        movementRepository.save(movement);
        productRepository.update(product);

        dataManager.saveAll();
    }

    // List all stock movements
    public List<StockMovement> getAllMovements() {
        return movementRepository.findAll();
    }

    // Show low-stock products
    public List<Product> getLowStockProducts() {
        return productRepository.findAll()
                .stream()
                .filter(product ->
                        product.getQuantity() <= product.getMinimumStock()
                )
                .toList();
    }
}
