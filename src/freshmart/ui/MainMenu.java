package freshmart.ui;

import freshmart.model.Administrator;
import freshmart.model.Customer;
import freshmart.model.FreshMartException;
import freshmart.service.BillingService;
import freshmart.service.CustomerService;
import freshmart.service.OrderService;
import freshmart.service.ProductCatalogue;

public class MainMenu extends Menu {
    private final Administrator admin;
    private final CustomerService customerService;
    private final ProductCatalogue catalogue;
    private final OrderService orderService;
    private final BillingService billingService;

    public MainMenu(ConsoleInput input, Administrator admin, CustomerService customerService,
                    ProductCatalogue catalogue, OrderService orderService, BillingService billingService) {
        super(input);
        this.admin = admin;
        this.customerService = customerService;
        this.catalogue = catalogue;
        this.orderService = orderService;
        this.billingService = billingService;
    }

    @Override
    protected String getTitle() {
        return "FRESHMART GROCERY DELIVERY";
    }

    @Override
    protected String[] getOptions() {
        return new String[]{"Administrator login", "Customer login (NIC)", "Register as a new customer"};
    }

    @Override
    protected String getBackLabel() {
        return "Exit";
    }

    @Override
    protected boolean handleOption(int option) throws FreshMartException {
        switch (option) {
            case 1 -> adminLogin();
            case 2 -> customerLogin();
            case 3 -> register();
            default -> {
                System.out.println("Thank you for using FreshMart. Goodbye!");
                return false;
            }
        }
        return true;
    }

    private void adminLogin() {
        String username = input.readText("Username: ");
        String password = input.readPassword("Password: ");
        if (!admin.checkLogin(username, password)) {
            System.out.println("\n  [!] That username and password don't match.");
            return;
        }
        new AdminMenu(input, catalogue, orderService).run();
    }

    private void customerLogin() {
        String nic = input.readText("Your NIC: ");
        Customer customer = customerService.findByNic(nic);
        if (customer == null) {
            System.out.println("\n  [!] No customer registered with NIC " + nic + ".");
            return;
        }
        new CustomerMenu(input, customer, customerService, catalogue, orderService, billingService).run();
    }

    private void register() throws FreshMartException {
        String nic = input.readText("NIC (old 123456789V or new 12 digits): ");
        String name = input.readText("Full name: ");
        String contact = input.readText("Contact number (10 digits): ");
        String address = input.readText("Delivery address: ");
        String email = input.readText("Email address: ");
        Customer customer = customerService.register(nic, name, contact, address, email);
        System.out.println("\nWelcome, " + customer.getName() + "! Registered with NIC " + customer.getNic()
                + ". Choose \"Customer login\" to start ordering.");
    }
}
