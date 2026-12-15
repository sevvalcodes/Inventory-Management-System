package estu.inventory.validation;

import java.lang.reflect.Field;

public class ValidationHelper {

    public static void validate(Object object) {
        for (Field field : object.getClass().getDeclaredFields()) {

            if (field.isAnnotationPresent(NotBlank.class)) {
                try {
                    field.setAccessible(true);
                    String value = (String) field.get(object);

                    if (value == null || value.isBlank()) {
                        throw new IllegalArgumentException(
                                field.getName() + " cannot be blank."
                        );
                    }

                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}

