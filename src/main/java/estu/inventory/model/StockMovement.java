package estu.inventory.model;

import estu.inventory.Identifiable;
import java.time.LocalDateTime;

public class StockMovement implements Identifiable<Integer> {

    private int movementId;
    private int productId;
    private String movementType;
    private int quantity;
    private LocalDateTime date;

    public StockMovement(int movementId, int productId,
                         String movementType, int quantity,
                         LocalDateTime date) {

        this.movementId = movementId;
        this.productId = productId;
        this.movementType = movementType;
        this.quantity = quantity;
        this.date = date;
    }

    public int getMovementId() {
        return movementId;
    }

    public int getProductId() {
        return productId;
    }

    public String getMovementType() {
        return movementType;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getDate() {
        return date;
    }

    @Override
    public String toString() {
        return "Movement ID: " + movementId +
                ", Product ID: " + productId +
                ", Type: " + movementType +
                ", Quantity: " + quantity +
                ", Date: " + date;
    }
    @Override
    public Integer getId() {
        return movementId;
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        StockMovement movement = (StockMovement) obj;
        return movementId == movement.movementId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(movementId);
    }
}
