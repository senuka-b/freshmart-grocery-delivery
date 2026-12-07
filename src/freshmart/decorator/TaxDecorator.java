package freshmart.decorator;

import freshmart.model.Category;
import freshmart.util.Money;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class TaxDecorator extends BillDecorator {
    private final Map<Category, BigDecimal> taxes = new EnumMap<>(Category.class);

    public TaxDecorator(Bill inner) {
        super(inner);
        // tax is on each category's value after discount, the delivery fee is not taxed
        for (Map.Entry<Category, BigDecimal> entry : inner.getCategoryAmounts().entrySet()) {
            taxes.put(entry.getKey(), entry.getKey().getPricing().calculateTax(entry.getValue()));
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
                    + Money.format(inner.getCategoryAmounts().get(category)), entry.getValue()));
        }
        return lines;
    }
}
