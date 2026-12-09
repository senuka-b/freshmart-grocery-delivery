package freshmart.strategy;

import freshmart.util.Money;

import java.math.BigDecimal;

public interface PricingStrategy {
    BigDecimal getDeliveryFee();

    BigDecimal getMinimumOrderValue();

    BigDecimal getDiscountRate();

    BigDecimal getTaxRate();

    default BigDecimal calculateDiscount(BigDecimal amount) {
        return Money.round(amount.multiply(getDiscountRate()));
    }

    default BigDecimal calculateTax(BigDecimal amount) {
        return Money.round(amount.multiply(getTaxRate()));
    }

    default boolean acceptsTotal(BigDecimal orderTotal) {
        return orderTotal.compareTo(getMinimumOrderValue()) >= 0;
    }

    default BigDecimal deliveryFeeFor(BigDecimal categoryAmount) {
        return getDeliveryFee();
    }
}
