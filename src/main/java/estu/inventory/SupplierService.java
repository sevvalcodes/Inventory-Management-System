package estu.inventory;

import estu.inventory.model.Supplier;
import estu.inventory.repository.FileRepository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class SupplierService {

    private final InventoryDataManager dataManager;
    private final FileRepository<Supplier, Integer> supplierRepository;

    public SupplierService(InventoryDataManager dataManager) {
        this.dataManager = dataManager;
        this.supplierRepository = dataManager.getSupplierRepository();
    }

    // Add a new supplier
    public void addSupplier(Supplier supplier) throws IOException {

        if (supplier.getName() == null || supplier.getName().isBlank()) {
            throw new IllegalArgumentException("Supplier name cannot be empty.");
        }

        Supplier newSupplier = new Supplier(
                dataManager.nextSupplierId(),
                supplier.getName(),
                supplier.getEmail(),
                supplier.getPhone()
        );

        supplierRepository.save(newSupplier);
        dataManager.saveAll();
    }


    // List all suppliers
    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    // Find supplier by ID
    public Optional<Supplier> findSupplierById(int supplierId) {
        return supplierRepository.findById(supplierId);
    }

    // Update supplier
    public void updateSupplier(Supplier supplier) throws IOException {

        if (supplierRepository.findById(supplier.getId()).isEmpty()) {
            throw new IllegalArgumentException("Supplier not found.");
        }

        if (supplier.getName() == null || supplier.getName().isBlank()) {
            throw new IllegalArgumentException("Supplier name cannot be empty.");
        }

        supplierRepository.update(supplier);
        dataManager.saveAll();
    }

    // Delete supplier
    public void deleteSupplier(int supplierId) throws IOException {

        if (supplierRepository.findById(supplierId).isEmpty()) {
            throw new IllegalArgumentException("Supplier not found.");
        }

        boolean hasProducts = dataManager.getProductRepository()
                .findAll()
                .stream()
                .anyMatch(product -> product.getSupplierId() == supplierId);

        if (hasProducts) {
            throw new IllegalArgumentException(
                    "Cannot delete supplier because it has registered products."
            );
        }

        supplierRepository.deleteById(supplierId);
        dataManager.saveAll();
    }
}