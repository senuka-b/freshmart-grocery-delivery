package freshmart.ui;

import freshmart.util.Money;

import java.io.Console;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleInput {
    private static final BigDecimal MAX_PRICE = Money.of("1000000");

    private final Scanner scanner = new Scanner(System.in);

    public String readText(String prompt) {
        while (true) {
            String value = readOptionalText(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("  This field cannot be empty.");
        }
    }

    public String readOptionalText(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println("\nInput closed, exiting FreshMart.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    // hidden typing when run in a real terminal, plain text when input is piped
    public String readPassword(String prompt) {
        Console console = System.console();
        if (console == null) {
            return readText(prompt);
        }
        char[] password = console.readPassword(prompt);
        return password == null ? "" : new String(password);
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            Integer number = parseInt(readText(prompt), min, max);
            if (number != null) {
                return number;
            }
            System.out.println("  Please enter a whole number between " + min + " and " + max + ".");
        }
    }

    // blank means the user wants to skip it
    public Integer readOptionalInt(String prompt, int min, int max) {
        while (true) {
            String value = readOptionalText(prompt);
            if (value.isEmpty()) {
                return null;
            }
            Integer number = parseInt(value, min, max);
            if (number != null) {
                return number;
            }
            System.out.println("  Please enter a whole number between " + min + " and " + max + ".");
        }
    }

    public BigDecimal readPrice(String prompt) {
        while (true) {
            BigDecimal price = parsePrice(readText(prompt));
            if (price != null) {
                return price;
            }
            System.out.println("  Please enter a price above 0, like 450 or 450.50.");
        }
    }

    public BigDecimal readOptionalPrice(String prompt) {
        while (true) {
            String value = readOptionalText(prompt);
            if (value.isEmpty()) {
                return null;
            }
            BigDecimal price = parsePrice(value);
            if (price != null) {
                return price;
            }
            System.out.println("  Please enter a price above 0, like 450 or 450.50.");
        }
    }

    public LocalDate readOptionalDate(String prompt) {
        while (true) {
            String value = readOptionalText(prompt);
            if (value.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                System.out.println("  Please use the format yyyy-MM-dd, for example 2026-12-20.");
            }
        }
    }

    public boolean confirm(String question) {
        while (true) {
            String answer = readText(question + " (y/n): ").toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("  Please answer y or n.");
        }
    }

    private Integer parseInt(String value, int min, int max) {
        try {
            int number = Integer.parseInt(value);
            return number >= min && number <= max ? number : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal parsePrice(String value) {
        try {
            BigDecimal price = Money.round(new BigDecimal(value.replace(",", "")));
            return price.signum() > 0 && price.compareTo(MAX_PRICE) <= 0 ? price : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
