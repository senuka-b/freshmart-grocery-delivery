package freshmart.model;

import freshmart.strategy.DairyPricing;
import freshmart.strategy.FruitsPricing;
import freshmart.strategy.HouseholdEssentialsPricing;
import freshmart.strategy.PricingStrategy;
import freshmart.strategy.VegetablesPricing;

// each category carries its own pricing strategy, a new category only needs a new constant
public enum Category {
    VEGETABLES("Vegetables", new VegetablesPricing()),
    FRUITS("Fruits", new FruitsPricing()),
    DAIRY("Dairy", new DairyPricing()),
    HOUSEHOLD_ESSENTIALS("Household Essentials", new HouseholdEssentialsPricing());

    private final String displayName;
    private final PricingStrategy pricing;

    Category(String displayName, PricingStrategy pricing) {
        this.displayName = displayName;
        this.pricing = pricing;
    }

    public String getDisplayName() {
        return displayName;
    }

    public PricingStrategy getPricing() {
        return pricing;
    }
}
