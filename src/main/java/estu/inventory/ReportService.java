package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.model.StockMovement;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportService {

    private final InventoryDataManager dataManager;

    public ReportService(InventoryDataManager dataManager) {
        this.dataManager = dataManager;
    }

    public List<Product> getStockReport() {
        return dataManager.getProductRepository()
                .findAll()
                .stream()
                .sorted(Comparator.comparing(Product::getName))
                .toList();
    }

    public List<Product> getLowStockReport() {
        return dataManager.getProductRepository()
                .findAll()
                .stream()
                .filter(product ->
                        product.getQuantity() <= product.getMinimumStock())
                .toList();
    }

    public Map<String, Integer> getMovementReport() {
        return dataManager.getMovementRepository()
                .findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        StockMovement::getMovementType,
                        Collectors.summingInt(StockMovement::getQuantity)
                ));
    }

    public void exportStockReport() throws IOException {
        List<String> lines = new ArrayList<>();

        lines.add("Product ID,Product Name,Price,Quantity,Minimum Stock,Supplier ID");

        for (Product p : getStockReport()) {
            String name = "\"" + p.getName().replace("\"", "\"\"") + "\"";

            lines.add(
                    p.getProductId() + "," +
                            name + "," +
                            p.getPrice() + "," +
                            p.getQuantity() + "," +
                            p.getMinimumStock() + "," +
                            p.getSupplierId()
            );
        }

        Path directory = Path.of("reports");
        Files.createDirectories(directory);

        Files.write(
                directory.resolve("stock_report.csv"),
                lines,
                StandardCharsets.UTF_8
        );

        System.out.println("Stock report exported successfully!");
    }
}
