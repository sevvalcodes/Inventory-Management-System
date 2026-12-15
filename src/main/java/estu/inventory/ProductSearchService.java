package estu.inventory;

import estu.inventory.model.Product;

import java.util.Comparator;
import java.util.List;

public class ProductSearchService {

    private final InventoryDataManager dataManager;

    public ProductSearchService(InventoryDataManager dataManager) {
        this.dataManager = dataManager;
    }

    // Search products by name
    public List<Product> searchByName(String name) {

        return dataManager.getProductRepository()
                .findAll()
                .stream()
                .filter(product ->
                        product.getName().toLowerCase()
                                .contains(name.toLowerCase())
                )
                .toList();
    }

    // Filter products by minimum price
    public List<Product> filterByMinimumPrice(double minPrice) {

        return dataManager.getProductRepository()
                .findAll()
                .stream()
                .filter(product -> product.getPrice() >= minPrice)
                .toList();
    }

    // Filter products by maximum price
    public List<Product> filterByMaximumPrice(double maxPrice) {

        return dataManager.getProductRepository()
                .findAll()
                .stream()
                .filter(product -> product.getPrice() <= maxPrice)
                .toList();
    }

    // Sort products by price
    public List<Product> sortByPrice() {

        return dataManager.getProductRepository()
                .findAll()
                .stream()
                .sorted(Comparator.comparing(Product::getPrice))
                .toList();
    }

    // Filter products by price range
    public List<Product> filterByPriceRange(
            double minPrice, double maxPrice) {

        if (minPrice < 0 || maxPrice < minPrice) {
            throw new IllegalArgumentException("Invalid price range.");
        }

        return dataManager.getProductRepository()
                .findAll()
                .stream()
                .filter(product ->
                        product.getPrice() >= minPrice
                                && product.getPrice() <= maxPrice
                )
                .toList();
    }
}
