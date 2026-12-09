package freshmart.ui;

import freshmart.model.Category;
import freshmart.model.Customer;
import freshmart.model.FreshMartException;
import freshmart.model.Invoice;
import freshmart.model.Order;
import freshmart.model.OrderLine;
import freshmart.model.Product;
import freshmart.strategy.PricingStrategy;
import freshmart.util.Money;

import java.util.List;
import java.util.Map;

public final class Display {
    public static final int WIDTH = 88;

    private static final String PRODUCT_ROW = "%-5s %-29s %-20s %14s %5s  %s%n";
    private static final String INVENTORY_ROW = "%-5s %-29s %14s %5s  %s%n";
    private static final String ORDER_ROW = "%-8s %-18s %-11s %-14s %15s  %s%n";
    private static final String LINE_ROW = "%-5s %-29s %-20s %12s %4s %13s%n";
    private static final String INDENT = " ".repeat(WIDTH - 68);

    private Display() {
    }

    public static void printProblems(FreshMartException e) {
        System.out.println();
        for (String message : e.getMessages()) {
            System.out.println("  [!] " + message);
        }
    }

    public static void printProducts(List<Product> products) {
        System.out.printf(PRODUCT_ROW, "ID", "Name", "Category", "Unit Price", "Stock", "Status");
        System.out.println("-".repeat(WIDTH));
        for (Product product : products) {
            System.out.printf(PRODUCT_ROW, product.getProductId(), product.getName(),
                    product.getCategory().getDisplayName(), Money.format(product.getUnitPrice()),
                    product.getStockQuantity(), product.getStockStatus().getDisplayName());
        }
    }

    public static void printInventory(Map<Category, List<Product>> grouped) {
        for (Map.Entry<Category, List<Product>> entry : grouped.entrySet()) {
            System.out.println("\n" + entry.getKey().getDisplayName() + " (" + entry.getValue().size() + " products)");
            System.out.printf(INVENTORY_ROW, "ID", "Name", "Unit Price", "Stock", "Status");
            System.out.println("-".repeat(WIDTH));
            for (Product product : entry.getValue()) {
                System.out.printf(INVENTORY_ROW, product.getProductId(), product.getName(),
                        Money.format(product.getUnitPrice()), product.getStockQuantity(),
                        product.getStockStatus().getDisplayName());
            }
        }
    }

    public static void printCategoryRates(Category category) {
        PricingStrategy pricing = category.getPricing();
        System.out.println("\n" + category.getDisplayName() + ": delivery fee " + Money.format(pricing.getDeliveryFee())
                + ", minimum order " + Money.format(pricing.getMinimumOrderValue())
                + ", discount " + Money.percent(pricing.getDiscountRate())
                + ", tax " + Money.percent(pricing.getTaxRate()));
    }

    public static void printOrders(List<Order> orders) {
        System.out.printf(ORDER_ROW, "Order", "Customer", "Delivery", "Slot", "Product Total", "Status");
        System.out.println("-".repeat(WIDTH));
        for (Order order : orders) {
            System.out.printf(ORDER_ROW, order.getOrderId(), order.getCustomer().getName(), order.getDeliveryDate(),
                    order.getTimeSlot().getLabel(), Money.format(order.getProductTotal()), order.getStatus());
        }
    }

    public static void printAccount(Customer customer) {
        System.out.println("\n  NIC              : " + customer.getNic());
        System.out.println("  Name             : " + customer.getName());
        System.out.println("  Contact          : " + customer.getContact());
        System.out.println("  Delivery address : " + customer.getDeliveryAddress());
        System.out.println("  Email            : " + customer.getEmail());
    }

    public static void printOrderSummary(Order order) {
        System.out.println("\nOrder " + order.getOrderId() + " for " + order.getCustomer().getName());
        System.out.println("Delivery: " + order.getDeliveryDate() + ", " + order.getTimeSlot().getLabel());
        printLines(order.getLines());
        System.out.println(INDENT + Money.line("Product total", order.getProductTotal()));
    }

    public static void printInvoice(Invoice invoice) {
        Order order = invoice.getOrder();
        Customer customer = invoice.getCustomer();
        System.out.println("\n" + "=".repeat(WIDTH));
        System.out.println("  FRESHMART INVOICE");
        System.out.println("=".repeat(WIDTH));
        System.out.println("  Invoice no.   : " + invoice.getInvoiceNumber());
        System.out.println("  Invoice date  : " + invoice.getIssueDate());
        System.out.println("  Order ID      : " + order.getOrderId() + " (" + order.getStatus() + ")");
        System.out.println("  Placed on     : " + order.getPlacedOn());
        System.out.println("  Delivery      : " + order.getDeliveryDate() + ", " + order.getTimeSlot().getLabel());
        System.out.println("-".repeat(WIDTH));
        System.out.println("  Customer NIC  : " + customer.getNic());
        System.out.println("  Name          : " + customer.getName());
        System.out.println("  Contact       : " + customer.getContact());
        System.out.println("  Address       : " + customer.getDeliveryAddress());
        System.out.println("  Email         : " + customer.getEmail());
        System.out.println("-".repeat(WIDTH));
        printLines(invoice.getLines());
        for (String line : invoice.getBillLines()) {
            System.out.println(INDENT + line);
        }
        System.out.println(INDENT + "-".repeat(68));
        System.out.println(INDENT + Money.line("FINAL PAYABLE", invoice.getFinalPayable()));
        System.out.println("=".repeat(WIDTH));
    }

    private static void printLines(List<OrderLine> lines) {
        System.out.printf(LINE_ROW, "ID", "Name", "Category", "Unit Price", "Qty", "Line Total");
        System.out.println("-".repeat(WIDTH));
        for (OrderLine line : lines) {
            System.out.printf(LINE_ROW, line.getProductId(), line.getProductName(),
                    line.getCategory().getDisplayName(), Money.format(line.getUnitPrice()),
                    line.getQuantity(), Money.format(line.getLineTotal()));
        }
        System.out.println("-".repeat(WIDTH));
    }
}
