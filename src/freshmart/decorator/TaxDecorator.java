package freshmart.decorator;

import freshmart.model.Category;
import freshmart.util.Money;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class TaxDecorator extends BillDecorator {
    private final Map<Category, BigDecimal> taxableAmounts = new EnumMap<>(Category.class);
    private final Map<Category, BigDecimal> taxes = new EnumMap<>(Category.class);

    public TaxDecorator(Bill inner, Map<Category, BigDecimal> subtotals, Map<Category, BigDecimal> discounts) {
        super(inner);
        for (Map.Entry<Category, BigDecimal> entry : subtotals.entrySet()) {
            Category category = entry.getKey();
            // tax is on the category value after its discount, the delivery fee is not taxed
            BigDecimal taxable = entry.getValue().subtract(discounts.getOrDefault(category, BigDecimal.ZERO));
            taxableAmounts.put(category, taxable);
            taxes.put(category, category.getPricing().calculateTax(taxable));
        }
    }

    @Override
    public BigDecimal getAdjustment() {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal tax : taxes.values()) {
            total = total.add(tax);
        }
        return Money.round(total);
    }

    @Override
    protected List<String> getOwnLines() {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<Category, BigDecimal> entry : taxes.entrySet()) {
            Category category = entry.getKey();
            String rate = Money.percent(category.getPricing().getTaxRate());
            lines.add(Money.plusLine("Tax " + category.getDisplayName() + " " + rate + " of "
                    + Money.format(taxableAmounts.get(category)), entry.getValue()));
        }
        return lines;
    }
}
