package freshmart.decorator;

import freshmart.model.Category;
import freshmart.util.Money;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class DiscountDecorator extends BillDecorator {
    public static final BigDecimal DISCOUNT_THRESHOLD = Money.of("10000");

    private final Map<Category, BigDecimal> subtotals;
    private final Map<Category, BigDecimal> discounts = new EnumMap<>(Category.class);

    public DiscountDecorator(Bill inner, Map<Category, BigDecimal> subtotals) {
        super(inner);
        this.subtotals = subtotals;
        // must be more than the threshold, exactly 10,000 gets nothing
        if (inner.getAmount().compareTo(DISCOUNT_THRESHOLD) > 0) {
            for (Map.Entry<Category, BigDecimal> entry : subtotals.entrySet()) {
                discounts.put(entry.getKey(), entry.getKey().getPricing().calculateDiscount(entry.getValue()));
            }
        }
    }

    public Map<Category, BigDecimal> getDiscounts() {
        return discounts;
    }

    // negative, because it reduces the bill
    @Override
    public BigDecimal getAdjustment() {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal discount : discounts.values()) {
            total = total.add(discount);
        }
        return Money.round(total).negate();
    }

    @Override
    protected List<String> getOwnLines() {
        List<String> lines = new ArrayList<>();
        if (discounts.isEmpty()) {
            lines.add(Money.line("Discount: not applied (needs over " + Money.format(DISCOUNT_THRESHOLD) + ")",
                    BigDecimal.ZERO));
            return lines;
        }
        for (Map.Entry<Category, BigDecimal> entry : discounts.entrySet()) {
            Category category = entry.getKey();
            String rate = Money.percent(category.getPricing().getDiscountRate());
            lines.add(Money.minusLine("Discount " + category.getDisplayName() + " " + rate + " of "
                    + Money.format(subtotals.get(category)), entry.getValue()));
        }
        return lines;
    }
}
