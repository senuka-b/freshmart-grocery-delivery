package freshmart.strategy;

import freshmart.util.Money;

import java.math.BigDecimal;

public class HouseholdEssentialsPricing implements PricingStrategy {
    private static final BigDecimal DELIVERY_FEE = Money.of("500");
    private static final BigDecimal MINIMUM_ORDER = Money.of("4000");
    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.10");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.10");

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
