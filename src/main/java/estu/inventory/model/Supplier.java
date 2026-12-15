package estu.inventory.model;

import estu.inventory.Identifiable;

public class Supplier implements Identifiable<Integer> {

    private int supplierId;
    private String name;
    private String email;
    private String phone;

    public Supplier(int supplierId, String name,
                    String email, String phone) {

        this.supplierId = supplierId;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public String toString() {
        return "Supplier ID: " + supplierId +
                ", Name: " + name +
                ", Email: " + email +
                ", Phone: " + phone;
    }
    @Override
    public Integer getId() {
        return supplierId;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Supplier supplier = (Supplier) obj;
        return supplierId == supplier.supplierId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(supplierId);
    }
}
