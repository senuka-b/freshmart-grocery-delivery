package freshmart.service;

import freshmart.decorator.Bill;
import freshmart.decorator.DeliveryFeeDecorator;
import freshmart.decorator.DiscountDecorator;
import freshmart.decorator.ProductTotalBill;
import freshmart.decorator.TaxDecorator;
import freshmart.model.Category;
import freshmart.model.Invoice;
import freshmart.model.Order;
import freshmart.model.OrderLine;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

public class BillingService {
    private final Clock clock;

    public BillingService(Clock clock) {
        this.clock = clock;
    }

    public Invoice createInvoice(Order order) {
        Map<Category, BigDecimal> subtotals = new EnumMap<>(Category.class);
        for (OrderLine line : order.getLines()) {
            subtotals.merge(line.getCategory(), line.getLineTotal(), BigDecimal::add);
        }

        // wrapped in the order the brief gives: total, discount, delivery fee, tax
        Bill productTotal = new ProductTotalBill(order.getLines());
        DiscountDecorator discount = new DiscountDecorator(productTotal, subtotals);
        DeliveryFeeDecorator deliveryFee = new DeliveryFeeDecorator(discount, subtotals.keySet());
        TaxDecorator tax = new TaxDecorator(deliveryFee, subtotals, discount.getDiscounts());
        Bill finalBill = tax;

        String invoiceNumber = "INV" + order.getOrderId().substring(3);
        return new Invoice(invoiceNumber, LocalDate.now(clock), order, productTotal.getAmount(),
                discount.getAdjustment().negate(), deliveryFee.getAdjustment(), tax.getAdjustment(),
                finalBill.getAmount(), finalBill.getLines());
    }
}
