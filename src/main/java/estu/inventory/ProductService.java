package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.repository.FileRepository;
import estu.inventory.validation.ValidationHelper;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class ProductService {

    private final InventoryDataManager dataManager;
    private final FileRepository<Product, Integer> productRepository;

    public ProductService(InventoryDataManager dataManager) {
        this.dataManager = dataManager;
        this.productRepository = dataManager.getProductRepository();
    }

    // Add a new product
    public void addProduct(Product product) throws IOException {

        if (product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }

        if (product.getPrice() <= 0 || product.getQuantity() < 0
                || product.getMinimumStock() < 0) {
            throw new IllegalArgumentException("Invalid product information.");
        }

        if (dataManager.getSupplierRepository()
                .findById(product.getSupplierId()).isEmpty()) {
            throw new IllegalArgumentException("Supplier does not exist.");
        }

        Product newProduct = new Product(
                dataManager.nextProductId(),
                product.getName(),
                product.getPrice(),
                product.getQuantity(),
                product.getMinimumStock(),
                product.getSupplierId()
        );
        ValidationHelper.validate(newProduct);

        productRepository.save(newProduct);
        dataManager.saveAll();
    }


    // List all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Find a product by ID
    public Optional<Product> findProductById(int productId) {
        return productRepository.findById(productId);
    }

    // Update an existing product
    public void updateProduct(Product product) throws IOException {

        if (productRepository.findById(product.getId()).isEmpty()) {
            throw new IllegalArgumentException("Product not found.");
        }

        if (product.getName() == null || product.getName().isBlank()
                || product.getPrice() <= 0
                || product.getQuantity() < 0
                || product.getMinimumStock() < 0) {
            throw new IllegalArgumentException("Invalid product information.");
        }

        if (dataManager.getSupplierRepository()
                .findById(product.getSupplierId()).isEmpty()) {
            throw new IllegalArgumentException("Supplier does not exist.");
        }

        ValidationHelper.validate(product);
        productRepository.update(product);
        dataManager.saveAll();
    }

    // Delete a product
    public void deleteProduct(int productId) throws IOException {

        if (productRepository.findById(productId).isEmpty()) {
            throw new IllegalArgumentException("Product not found.");
        }

        productRepository.deleteById(productId);
        dataManager.saveAll();
    }
}