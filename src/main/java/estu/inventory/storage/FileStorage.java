package estu.inventory.storage;

import estu.inventory.model.Product;
import estu.inventory.model.Supplier;
import estu.inventory.model.StockMovement;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FileStorage {

    private final Path dataDirectory;

    public FileStorage(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private String[] parseCsv(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (quoted && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }

        fields.add(field.toString());
        return fields.toArray(new String[0]);
    }

    private void writeFile(String fileName, List<String> lines)
            throws IOException {

        Files.createDirectories(dataDirectory);

        Path file = dataDirectory.resolve(fileName);
        Path tempFile = dataDirectory.resolve(fileName + ".tmp");

        try (BufferedWriter writer = Files.newBufferedWriter(tempFile)) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }

        try {
            Files.move(tempFile, file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tempFile, file,
                    StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private List<String> readFile(String fileName) throws IOException {
        Path file = dataDirectory.resolve(fileName);
        List<String> lines = new ArrayList<>();

        if (!Files.exists(file)) {
            return lines;
        }

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
        }

        return lines;
    }

    public void saveProducts(List<Product> products) throws IOException {
        List<String> lines = new ArrayList<>();

        for (Product p : products) {
            lines.add(p.getProductId() + "," +
                    csv(p.getName()) + "," +
                    p.getPrice() + "," +
                    p.getQuantity() + "," +
                    p.getMinimumStock() + "," +
                    p.getSupplierId());
        }

        writeFile("products.csv", lines);
    }

    public List<Product> loadProducts() throws IOException {
        List<Product> products = new ArrayList<>();

        for (String line : readFile("products.csv")) {
            String[] d = parseCsv(line);

            if (d.length != 6) continue;

            try {
                products.add(new Product(
                        Integer.parseInt(d[0]), d[1],
                        Double.parseDouble(d[2]),
                        Integer.parseInt(d[3]),
                        Integer.parseInt(d[4]),
                        Integer.parseInt(d[5])
                ));
            } catch (NumberFormatException e) {
                System.out.println("Invalid product record skipped.");
            }
        }

        return products;
    }

    public void saveSuppliers(List<Supplier> suppliers) throws IOException {
        List<String> lines = new ArrayList<>();

        for (Supplier s : suppliers) {
            lines.add(s.getSupplierId() + "," +
                    csv(s.getName()) + "," +
                    csv(s.getEmail()) + "," +
                    csv(s.getPhone()));
        }

        writeFile("suppliers.csv", lines);
    }

    public List<Supplier> loadSuppliers() throws IOException {
        List<Supplier> suppliers = new ArrayList<>();

        for (String line : readFile("suppliers.csv")) {
            String[] d = parseCsv(line);

            if (d.length != 4) continue;

            try {
                suppliers.add(new Supplier(
                        Integer.parseInt(d[0]), d[1], d[2], d[3]
                ));
            } catch (NumberFormatException e) {
                System.out.println("Invalid supplier record skipped.");
            }
        }

        return suppliers;
    }

    public void saveMovements(List<StockMovement> movements)
            throws IOException {
        List<String> lines = new ArrayList<>();

        for (StockMovement m : movements) {
            lines.add(m.getMovementId() + "," +
                    m.getProductId() + "," +
                    csv(m.getMovementType()) + "," +
                    m.getQuantity() + "," +
                    csv(m.getDate().toString()));
        }

        writeFile("movements.csv", lines);
    }

    public List<StockMovement> loadMovements() throws IOException {
        List<StockMovement> movements = new ArrayList<>();

        for (String line : readFile("movements.csv")) {
            String[] d = parseCsv(line);

            if (d.length != 5) continue;

            try {
                movements.add(new StockMovement(
                        Integer.parseInt(d[0]),
                        Integer.parseInt(d[1]),
                        d[2],
                        Integer.parseInt(d[3]),
                        LocalDateTime.parse(d[4])
                ));
            } catch (NumberFormatException |
                     java.time.format.DateTimeParseException e) {
                System.out.println("Invalid movement record skipped.");
            }
        }

        return movements;
    }
}
