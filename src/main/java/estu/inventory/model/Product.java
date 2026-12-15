package estu.inventory.model;

import estu.inventory.Identifiable;
import estu.inventory.validation.NotBlank;

public class Product implements Identifiable<Integer> {

    private int productId;

    @NotBlank
    private String name;

    private double price;
    private int quantity;
    private int minimumStock;
    private int supplierId;

    public Product(int productId, String name, double price,
                   int quantity, int minimumStock, int supplierId) {

        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.minimumStock = minimumStock;
        this.supplierId = supplierId;
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getMinimumStock() {
        return minimumStock;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setMinimumStock(int minimumStock) {
        this.minimumStock = minimumStock;
    }

    @Override
    public String toString() {
        return "Product ID: " + productId +
                ", Name: " + name +
                ", Price: " + price +
                ", Quantity: " + quantity +
                ", Minimum Stock: " + minimumStock +
                ", Supplier ID: " + supplierId;
    }
    @Override
    public Integer getId() {
        return productId;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Product product = (Product) obj;
        return productId == product.productId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(productId);
    }

}