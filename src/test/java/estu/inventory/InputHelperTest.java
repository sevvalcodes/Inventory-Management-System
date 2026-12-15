package estu.inventory;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class InputHelperTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;

    @BeforeEach
    void captureOutput() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    // ---------- readInt ----------

    @Test
    void readInt_returnsTheNumber() {
        assertEquals(42, InputHelper.readInt(new Scanner("42\n"), "Number: "));
    }

    @Test
    void readInt_asksAgainAfterInvalidInput() {
        int value = InputHelper.readInt(new Scanner("abc\n4.5\n7\n"), "Number: ");

        assertEquals(7, value);
        assertTrue(output.toString().contains("Please enter a valid integer."));
    }

    @Test
    void readInt_printsThePrompt() {
        InputHelper.readInt(new Scanner("1\n"), "Quantity: ");

        assertTrue(output.toString().contains("Quantity: "));
    }

    // ---------- readDouble ----------

    @Test
    void readDouble_acceptsDot() {
        assertEquals(3.5, InputHelper.readDouble(new Scanner("3.5\n"), "Price: "));
    }

    @Test
    void readDouble_acceptsCommaAsDecimalSeparator() {
        assertEquals(3.5, InputHelper.readDouble(new Scanner("3,5\n"), "Price: "));
    }

    @Test
    void readDouble_asksAgainAfterInvalidInput() {
        double value = InputHelper.readDouble(new Scanner("abc\n2.25\n"), "Price: ");

        assertEquals(2.25, value);
        assertTrue(output.toString().contains("Please enter a valid number."));
    }

    // ---------- readString ----------

    @Test
    void readString_returnsTheText() {
        assertEquals("hello world", InputHelper.readString(new Scanner("hello world\n"), "Name: "));
    }

    @Test
    void readString_skipsEmptyAndBlankLines() {
        String value = InputHelper.readString(new Scanner("\n   \nPen\n"), "Name: ");

        assertEquals("Pen", value);
        assertTrue(output.toString().contains("This field cannot be empty."));
    }
}
