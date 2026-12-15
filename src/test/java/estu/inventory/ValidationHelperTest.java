package estu.inventory;

import estu.inventory.model.Product;
import estu.inventory.model.Supplier;
import estu.inventory.validation.ValidationHelper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationHelperTest {

    @Test
    void validProduct_passes() {
        assertDoesNotThrow(() -> ValidationHelper.validate(new Product(1, "Pen", 2.5, 1, 1, 1)));
    }

    @Test
    void blankName_throwsWithFieldNameInMessage() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ValidationHelper.validate(new Product(1, "   ", 2.5, 1, 1, 1)));
        assertEquals("name cannot be blank.", ex.getMessage());
    }

    @Test
    void emptyName_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> ValidationHelper.validate(new Product(1, "", 2.5, 1, 1, 1)));
    }

    @Test
    void nullName_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> ValidationHelper.validate(new Product(1, null, 2.5, 1, 1, 1)));
    }

    @Test
    void classWithoutNotBlankFields_isAlwaysValid() {
        // Supplier has no @NotBlank fields, so even a blank name is not caught here.
        assertDoesNotThrow(() -> ValidationHelper.validate(new Supplier(1, "", "", "")));
    }
}
