package freshmart.decorator;

import freshmart.model.OrderLine;
import freshmart.util.Money;

import java.math.BigDecimal;
import java.util.List;

public class ProductTotalBill implements Bill {
    private final BigDecimal total;

    public ProductTotalBill(List<OrderLine> orderLines) {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderLine line : orderLines) {
            sum = sum.add(line.getLineTotal());
        }
        this.total = Money.round(sum);
    }

    @Override
    public BigDecimal getAmount() {
        return total;
    }

    @Override
    public List<String> getLines() {
        return List.of(Money.line("Product total", total));
    }
}
