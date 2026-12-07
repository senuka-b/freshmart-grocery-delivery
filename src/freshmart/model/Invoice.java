package freshmart.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// a snapshot made at billing time, nothing in here changes afterwards
public class Invoice {
    private final String invoiceNumber;
    private final LocalDate issueDate;
    private final Order order;
    private final Customer customer;
    private final List<OrderLine> lines;
    private final BigDecimal productTotal;
    private final BigDecimal discount;
    private final BigDecimal deliveryFee;
    private final BigDecimal tax;
    private final BigDecimal finalPayable;
    private final List<String> billLines;

    public Invoice(String invoiceNumber, LocalDate issueDate, Order order, BigDecimal productTotal,
                   BigDecimal discount, BigDecimal deliveryFee, BigDecimal tax, BigDecimal finalPayable,
                   List<String> billLines) {
        this.invoiceNumber = invoiceNumber;
        this.issueDate = issueDate;
        this.order = order;
        this.customer = order.getCustomer();
        this.lines = order.getLines();
        this.productTotal = productTotal;
        this.discount = discount;
        this.deliveryFee = deliveryFee;
        this.tax = tax;
        this.finalPayable = finalPayable;
        this.billLines = List.copyOf(billLines);
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public Order getOrder() {
        return order;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public BigDecimal getProductTotal() {
        return productTotal;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public BigDecimal getFinalPayable() {
        return finalPayable;
    }

    public List<String> getBillLines() {
        return billLines;
    }
}
