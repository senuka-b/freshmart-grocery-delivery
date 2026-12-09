package freshmart.decorator;

import freshmart.model.Category;
import freshmart.util.Money;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DeliveryFeeDecorator extends BillDecorator {
    private final BigDecimal fee;
    private final Category feeCategory;

    public DeliveryFeeDecorator(Bill inner) {
        super(inner);
        // one delivery per order, so the highest fee among the categories is charged
        BigDecimal highest = BigDecimal.ZERO;
        Category highestCategory = null;
        for (Map.Entry<Category, BigDecimal> entry : inner.getCategoryAmounts().entrySet()) {
            BigDecimal categoryFee = entry.getKey().getPricing().deliveryFeeFor(entry.getValue());
            if (highestCategory == null || categoryFee.compareTo(highest) > 0) {
                highest = categoryFee;
                highestCategory = entry.getKey();
            }
        }
        this.fee = Money.round(highest);
        this.feeCategory = highestCategory;
    }

    @Override
    public BigDecimal getAdjustment() {
        return fee;
    }

    @Override
    protected List<String> getOwnLines() {
        String label = feeCategory == null ? "Delivery fee" : "Delivery fee (highest: " + feeCategory.getDisplayName() + ")";
        return List.of(Money.plusLine(label, fee));
    }
}
