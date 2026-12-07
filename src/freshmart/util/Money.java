package freshmart.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public final class Money {
    private static final String LINE_FORMAT = "%-52s%16s";

    private Money() {
    }

    public static BigDecimal of(String text) {
        return round(new BigDecimal(text));
    }

    // every money value is kept at 2 decimal places, half up
    public static BigDecimal round(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static String format(BigDecimal value) {
        return String.format(Locale.US, "LKR %,.2f", value);
    }

    public static String percent(BigDecimal rate) {
        return rate.movePointRight(2).stripTrailingZeros().toPlainString() + "%";
    }

    public static String line(String label, BigDecimal amount) {
        return String.format(LINE_FORMAT, label, format(amount));
    }

    public static String minusLine(String label, BigDecimal amount) {
        return String.format(LINE_FORMAT, label, "- " + format(amount));
    }

    public static String plusLine(String label, BigDecimal amount) {
        return String.format(LINE_FORMAT, label, "+ " + format(amount));
    }
}
