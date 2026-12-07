package freshmart.strategy;

import freshmart.util.Money;

import java.math.BigDecimal;

public class VegetablesPricing implements PricingStrategy {
    private static final BigDecimal DELIVERY_FEE = Money.of("300");
    private static final BigDecimal MINIMUM_ORDER = Money.of("2000");
    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.05");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.05");

    @Override
    public BigDecimal getDeliveryFee() {
        return DELIVERY_FEE;
    }

    @Override
    public BigDecimal getMinimumOrderValue() {
        return MINIMUM_ORDER;
    }

    @Override
    public BigDecimal getDiscountRate() {
        return DISCOUNT_RATE;
    }

    @Override
    public BigDecimal getTaxRate() {
        return TAX_RATE;
    }
}
