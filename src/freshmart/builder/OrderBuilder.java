package freshmart.builder;

import freshmart.model.Category;
import freshmart.model.Customer;
import freshmart.model.FreshMartException;
import freshmart.model.Order;
import freshmart.model.OrderLine;
import freshmart.model.Product;
import freshmart.model.TimeSlot;
import freshmart.state.PlacedState;
import freshmart.strategy.PricingStrategy;
import freshmart.util.Money;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderBuilder {
    public static final int MAX_DAYS_AHEAD = 14;

    private final Clock clock;
    private final String orderId;
    private Customer customer;
    private final Map<Product, Integer> quantities = new LinkedHashMap<>();
    private LocalDate deliveryDate;
    private TimeSlot timeSlot;

    public OrderBuilder(Clock clock, String orderId) {
        this.clock = clock;
        this.orderId = orderId;
    }

    public OrderBuilder forCustomer(Customer customer) {
        this.customer = customer;
        return this;
    }

    // adding the same product again just adds to its quantity
    public OrderBuilder addProduct(Product product, int quantity) {
        quantities.merge(product, quantity, Integer::sum);
        return this;
    }

    public OrderBuilder deliverOn(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }

    public OrderBuilder inSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
        return this;
    }

    // checks every rule and reports all the broken ones together
    public Order build() throws FreshMartException {
        List<String> problems = new ArrayList<>();
        LocalDate today = LocalDate.now(clock);

        if (customer == null) {
            problems.add("The order needs a customer.");
        }
        if (quantities.isEmpty()) {
            problems.add("The order must contain at least one product.");
        }

        List<OrderLine> lines = new ArrayList<>();
        for (Map.Entry<Product, Integer> entry : quantities.entrySet()) {
            Product product = entry.getKey();
            int quantity = entry.getValue();
            if (quantity < 1) {
                problems.add("Quantity for " + product.getName() + " must be at least 1.");
            } else if (!product.isInStock()) {
                problems.add(product.getName() + " is " + product.getStockStatus().getDisplayName()
                        + " and can't be ordered.");
            } else if (quantity > product.getStockQuantity()) {
                problems.add("Only " + product.getStockQuantity() + " of " + product.getName()
                        + " in stock, but " + quantity + " were asked for.");
            }
            lines.add(new OrderLine(product, quantity));
        }

        checkDeliveryDate(today, problems);
        if (timeSlot == null) {
            problems.add("Please choose a delivery time slot.");
        }
        checkMinimumValue(lines, problems);

        if (!problems.isEmpty()) {
            throw new FreshMartException(problems);
        }

        Order order = new Order(orderId, customer, lines, deliveryDate, timeSlot, today);
        order.setInitialState(new PlacedState());
        return order;
    }

    private void checkDeliveryDate(LocalDate today, List<String> problems) {
        if (deliveryDate == null) {
            problems.add("Please choose a delivery date.");
        } else if (deliveryDate.isBefore(today)) {
            problems.add("The delivery date can't be in the past.");
        } else if (deliveryDate.equals(today)) {
            problems.add("Same-day delivery is not allowed, choose tomorrow or later.");
        } else if (deliveryDate.isAfter(today.plusDays(MAX_DAYS_AHEAD))) {
            problems.add("Delivery can be booked up to " + MAX_DAYS_AHEAD + " days ahead (latest "
                    + today.plusDays(MAX_DAYS_AHEAD) + ").");
        }
    }

    // the highest minimum order value among the categories in the order applies
    private void checkMinimumValue(List<OrderLine> lines, List<String> problems) {
        if (lines.isEmpty()) {
            return;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            total = total.add(line.getLineTotal());
        }
        BigDecimal required = BigDecimal.ZERO;
        Category strictest = null;
        for (OrderLine line : lines) {
            PricingStrategy pricing = line.getCategory().getPricing();
            BigDecimal minimum = pricing.getMinimumOrderValue();
            if (!pricing.acceptsTotal(total) && (strictest == null || minimum.compareTo(required) > 0)) {
                required = minimum;
                strictest = line.getCategory();
            }
        }
        if (strictest != null) {
            problems.add("Product total " + Money.format(total) + " is below the minimum order value of "
                    + Money.format(required) + " (" + strictest.getDisplayName() + ").");
        }
    }
}
