package freshmart.service;

import freshmart.decorator.Bill;
import freshmart.decorator.DeliveryFeeDecorator;
import freshmart.decorator.DiscountDecorator;
import freshmart.decorator.ProductTotalBill;
import freshmart.decorator.TaxDecorator;
import freshmart.model.Invoice;
import freshmart.model.Order;

import java.time.Clock;
import java.time.LocalDate;

public class BillingService {
    private final Clock clock;

    public BillingService(Clock clock) {
        this.clock = clock;
    }

    public Invoice createInvoice(Order order) {
        // wrapped in the order the brief gives: total, discount, delivery fee, tax
        Bill productTotal = new ProductTotalBill(order.getLines());
        DiscountDecorator discount = new DiscountDecorator(productTotal);
        DeliveryFeeDecorator deliveryFee = new DeliveryFeeDecorator(discount);
        TaxDecorator tax = new TaxDecorator(deliveryFee);
        Bill finalBill = tax;

        String invoiceNumber = "INV" + order.getOrderId().substring(3);
        return new Invoice(invoiceNumber, LocalDate.now(clock), order, productTotal.getAmount(),
                discount.getAdjustment().negate(), deliveryFee.getAdjustment(), tax.getAdjustment(),
                finalBill.getAmount(), finalBill.getLines());
    }
}
