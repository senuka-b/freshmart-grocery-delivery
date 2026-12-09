package freshmart.decorator;

import freshmart.model.Category;
import freshmart.model.OrderLine;
import freshmart.util.Money;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ProductTotalBill implements Bill {
    private final Map<Category, BigDecimal> categoryAmounts = new EnumMap<>(Category.class);
    private final BigDecimal total;

    public ProductTotalBill(List<OrderLine> orderLines) {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderLine line : orderLines) {
            categoryAmounts.merge(line.getCategory(), line.getLineTotal(), BigDecimal::add);
            sum = sum.add(line.getLineTotal());
        }
        this.total = Money.round(sum);
    }

    @Override
    public BigDecimal getAmount() {
        return total;
    }

    @Override
    public Map<Category, BigDecimal> getCategoryAmounts() {
        return Collections.unmodifiableMap(categoryAmounts);
    }

    @Override
    public List<String> getLines() {
        return List.of(Money.line("Product total", total));
    }
}
