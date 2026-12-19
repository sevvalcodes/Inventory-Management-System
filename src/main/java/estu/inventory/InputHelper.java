package estu.inventory;

import java.util.Scanner;

public class InputHelper {

    public static int readInt(Scanner scanner, String message) {

        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.err.println("Please enter a valid integer.");
            }
        }
    }

    public static double readDouble(Scanner scanner, String message) {

        while (true) {
            System.out.print(message);
            try {
                return Double.parseDouble(
                        scanner.nextLine().replace(",", ".")
                );
            } catch (NumberFormatException e) {
                System.err.println("Please enter a valid number.");
            }
        }
    }

    public static String readString(Scanner scanner, String message) {

        while (true) {
            System.out.print(message);
            String value = scanner.nextLine();

            if (!value.isBlank()) {
                return value;
            }

            System.err.println("This field cannot be empty.");
        }
    }
}
