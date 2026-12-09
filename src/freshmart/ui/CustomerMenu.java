package freshmart.ui;

import freshmart.builder.OrderBuilder;
import freshmart.model.Category;
import freshmart.model.Customer;
import freshmart.model.FreshMartException;
import freshmart.model.Order;
import freshmart.model.Product;
import freshmart.model.TimeSlot;
import freshmart.service.BillingService;
import freshmart.service.CustomerService;
import freshmart.service.OrderService;
import freshmart.service.ProductCatalogue;

import java.time.LocalDate;
import java.util.List;

public class CustomerMenu extends Menu {
    private static final int MAX_QUANTITY = 1000;

    private final Customer customer;
    private final CustomerService customerService;
    private final ProductCatalogue catalogue;
    private final OrderService orderService;
    private final BillingService billingService;

    public CustomerMenu(ConsoleInput input, Customer customer, CustomerService customerService,
                        ProductCatalogue catalogue, OrderService orderService, BillingService billingService) {
        super(input);
        this.customer = customer;
        this.customerService = customerService;
        this.catalogue = catalogue;
        this.orderService = orderService;
        this.billingService = billingService;
    }

    @Override
    protected String getTitle() {
        return "CUSTOMER MENU - " + customer.getName();
    }

    @Override
    protected String[] getOptions() {
        return new String[]{
                "View my account", "Update my account", "Browse by category", "Search products",
                "Place an order", "View order history", "Cancel an order", "View invoice",
                "View notifications"
        };
    }

    @Override
    protected String getBackLabel() {
        return "Log out";
    }

    @Override
    protected boolean handleOption(int option) throws FreshMartException {
        switch (option) {
            case 1 -> Display.printAccount(customer);
            case 2 -> updateAccount();
            case 3 -> browseByCategory();
            case 4 -> searchProducts();
            case 5 -> placeOrder();
            case 6 -> viewHistory();
            case 7 -> cancelOrder();
            case 8 -> viewInvoice();
            case 9 -> viewNotifications();
            default -> {
                return false;
            }
        }
        return true;
    }

    private void updateAccount() throws FreshMartException {
        System.out.println("NIC " + customer.getNic() + " can't be changed. Press Enter to keep a value.");
        String name = input.readOptionalText("Full name [" + customer.getName() + "]: ");
        String contact = input.readOptionalText("Contact number [" + customer.getContact() + "]: ");
        String address = input.readOptionalText("Delivery address [" + customer.getDeliveryAddress() + "]: ");
        String email = input.readOptionalText("Email [" + customer.getEmail() + "]: ");
        customerService.update(customer,
                name.isEmpty() ? customer.getName() : name,
                contact.isEmpty() ? customer.getContact() : contact,
                address.isEmpty() ? customer.getDeliveryAddress() : address,
                email.isEmpty() ? customer.getEmail() : email);
        System.out.println("\nAccount updated.");
        Display.printAccount(customer);
    }

    private void browseByCategory() {
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            System.out.println("  " + (i + 1) + ". " + categories[i].getDisplayName());
        }
        Category category = categories[input.readInt("Category (1-" + categories.length + "): ", 1, categories.length) - 1];
        Display.printCategoryRates(category);
        Display.printProducts(catalogue.getByCategory(category));
    }

    private void searchProducts() {
        System.out.println("  1. By product name");
        System.out.println("  2. By product ID");
        int mode = input.readInt("Search by (1-2): ", 1, 2);
        String text = input.readText(mode == 1 ? "Name contains: " : "Product ID: ");
        List<Product> found;
        if (mode == 1) {
            found = catalogue.searchByName(text);
        } else {
            Product product = catalogue.searchById(text);
            found = product == null ? List.of() : List.of(product);
        }
        if (found.isEmpty()) {
            System.out.println("\nNo products found for \"" + text + "\".");
            return;
        }
        System.out.println();
        Display.printProducts(found);
    }

    private void placeOrder() throws FreshMartException {
        OrderBuilder builder = orderService.newBuilder().forCustomer(customer);
        System.out.println("Use Browse or Search to find product IDs. Press Enter on the ID when you are done.");
        while (true) {
            String productId = input.readOptionalText("Product ID: ");
            if (productId.isEmpty()) {
                break;
            }
            Product product = catalogue.searchById(productId);
            if (product == null) {
                System.out.println("  No product with ID " + productId + ".");
                continue;
            }
            int quantity = input.readInt("Quantity of " + product.getName() + ": ", 1, MAX_QUANTITY);
            builder.addProduct(product, quantity);
        }

        LocalDate today = orderService.today();
        System.out.println("\nDelivery date: tomorrow (" + today.plusDays(1) + ") up to "
                + OrderBuilder.MAX_DAYS_AHEAD + " days ahead (" + today.plusDays(OrderBuilder.MAX_DAYS_AHEAD) + ").");
        builder.deliverOn(input.readOptionalDate("Delivery date (yyyy-MM-dd): "));
        TimeSlot[] slots = TimeSlot.values();
        for (int i = 0; i < slots.length; i++) {
            System.out.println("  " + (i + 1) + ". " + slots[i].getLabel());
        }
        Integer slot = input.readOptionalInt("Time slot (1-" + slots.length + "): ", 1, slots.length);
        builder.inSlot(slot == null ? null : slots[slot - 1]);

        Order order = builder.build();
        Display.printOrderSummary(order);
        if (!input.confirm("\nPlace this order?")) {
            System.out.println("\nOrder discarded, nothing was changed.");
            return;
        }
        System.out.println();
        orderService.placeOrder(order);
        System.out.println("\nOrder " + order.getOrderId() + " placed. Use \"View invoice\" to see the final bill.");
    }

    private void viewHistory() throws FreshMartException {
        List<Order> orders = orderService.getOrdersFor(customer);
        if (orders.isEmpty()) {
            throw new FreshMartException("You have no orders yet.");
        }
        System.out.println();
        Display.printOrders(orders);
    }

    private void cancelOrder() throws FreshMartException {
        viewHistory();
        String orderId = input.readText("\nOrder ID to cancel: ");
        System.out.println();
        orderService.cancelOrder(customer, orderId);
        System.out.println("\nOrder " + orderId.toUpperCase() + " cancelled and its stock returned.");
    }

    private void viewInvoice() throws FreshMartException {
        viewHistory();
        String orderId = input.readText("\nOrder ID for the invoice: ");
        Order order = orderService.findOrder(orderId);
        if (order.getCustomer() != customer) {
            throw new FreshMartException("No order with ID " + orderId + " in your history.");
        }
        if (!order.isBillable()) {
            throw new FreshMartException("Order " + order.getOrderId() + " is " + order.getStatus()
                    + ", so there is nothing to pay.");
        }
        Display.printInvoice(billingService.createInvoice(order));
    }

    private void viewNotifications() {
        List<String> inbox = customer.getInbox();
        if (inbox.isEmpty()) {
            System.out.println("\nNo notifications yet.");
            return;
        }
        System.out.println("\nYour notifications (" + inbox.size() + "):");
        for (int i = 0; i < inbox.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + inbox.get(i));
        }
    }
}
