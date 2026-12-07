package freshmart;

import freshmart.builder.OrderBuilder;
import freshmart.model.Administrator;
import freshmart.model.Category;
import freshmart.model.Customer;
import freshmart.model.Order;
import freshmart.model.TimeSlot;
import freshmart.observer.SmsNotifier;
import freshmart.service.BillingService;
import freshmart.service.CustomerService;
import freshmart.service.OrderException;
import freshmart.service.OrderService;
import freshmart.service.ProductCatalogue;
import freshmart.ui.ConsoleInput;
import freshmart.ui.MainMenu;
import freshmart.util.Money;

import java.io.PrintStream;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Duration;

public class FreshMartApp {
    public static void main(String[] args) {
        Clock clock = Clock.systemDefaultZone();
        ProductCatalogue catalogue = new ProductCatalogue();
        CustomerService customerService = new CustomerService();
        OrderService orderService = new OrderService(clock, new SmsNotifier());
        BillingService billingService = new BillingService(clock);
        Administrator admin = new Administrator("admin", "admin123", "FreshMart Administrator",
                "admin@freshmart.lk", "0112345678");

        // the seed orders send notifications too, so keep them off the screen
        PrintStream screen = System.out;
        System.setOut(new PrintStream(PrintStream.nullOutputStream()));
        try {
            loadSampleData(clock, catalogue, customerService, orderService);
        } catch (OrderException e) {
            System.setOut(screen);
            System.out.println("Could not load sample data: " + e.getMessage());
            return;
        }
        System.setOut(screen);

        System.out.println("FreshMart Grocery Delivery System");
        new MainMenu(new ConsoleInput(), admin, customerService, catalogue, orderService, billingService).run();
    }

    private static void loadSampleData(Clock clock, ProductCatalogue catalogue, CustomerService customerService,
                                       OrderService orderService) throws OrderException {
        catalogue.add("Carrots 1kg", Category.VEGETABLES, Money.of("480"), 40);
        catalogue.add("Leeks 500g", Category.VEGETABLES, Money.of("260"), 25);
        catalogue.add("Green Chillies 250g", Category.VEGETABLES, Money.of("220"), 6);
        catalogue.add("Tomatoes 1kg", Category.VEGETABLES, Money.of("520"), 0);
        catalogue.add("Bananas (Ambul) 1kg", Category.FRUITS, Money.of("380"), 60);
        catalogue.add("Mangoes (Karthakolomban) 1kg", Category.FRUITS, Money.of("950"), 30);
        catalogue.add("Red Apples 1kg", Category.FRUITS, Money.of("1450"), 8);
        catalogue.add("Fresh Milk 1L", Category.DAIRY, Money.of("590"), 50);
        catalogue.add("Cheddar Cheese 200g", Category.DAIRY, Money.of("1350"), 20);
        catalogue.add("Yoghurt 4-pack", Category.DAIRY, Money.of("480"), 35);
        catalogue.add("Butter 200g", Category.DAIRY, Money.of("1150"), 0);
        catalogue.add("Dishwash Liquid 500ml", Category.HOUSEHOLD_ESSENTIALS, Money.of("650"), 45);
        catalogue.add("Laundry Powder 1kg", Category.HOUSEHOLD_ESSENTIALS, Money.of("1250"), 30);
        catalogue.add("Toilet Tissue 10-pack", Category.HOUSEHOLD_ESSENTIALS, Money.of("1890"), 25);

        Customer kasun = customerService.register("199512345678", "Kasun Perera", "0771234567",
                "12 Temple Road, Nugegoda", "kasun.perera@gmail.com");
        Customer nimali = customerService.register("887654321V", "Nimali Fernando", "0712345678",
                "45 Lake Drive, Kandy", "nimali.fernando@gmail.com");

        // older orders are built with a clock that is a few days behind, so the same builder rules still hold
        Clock twoDaysAgo = Clock.offset(clock, Duration.ofDays(-2));
        Clock sevenDaysAgo = Clock.offset(clock, Duration.ofDays(-7));

        Order placed = new OrderBuilder(clock, orderService.nextOrderId())
                .forCustomer(kasun)
                .addProduct(catalogue.searchById("P001"), 3)
                .addProduct(catalogue.searchById("P002"), 3)
                .deliverOn(LocalDate.now(clock).plusDays(3))
                .inSlot(TimeSlot.MORNING)
                .build();
        orderService.placeOrder(placed);

        Order outForDelivery = new OrderBuilder(twoDaysAgo, orderService.nextOrderId())
                .forCustomer(kasun)
                .addProduct(catalogue.searchById("P006"), 2)
                .addProduct(catalogue.searchById("P008"), 2)
                .deliverOn(LocalDate.now(twoDaysAgo).plusDays(3))
                .inSlot(TimeSlot.LATE_MORNING)
                .build();
        orderService.placeOrder(outForDelivery);
        outForDelivery.dispatch();

        Order delivered = new OrderBuilder(sevenDaysAgo, orderService.nextOrderId())
                .forCustomer(nimali)
                .addProduct(catalogue.searchById("P006"), 4)
                .addProduct(catalogue.searchById("P009"), 3)
                .addProduct(catalogue.searchById("P013"), 2)
                .deliverOn(LocalDate.now(sevenDaysAgo).plusDays(2))
                .inSlot(TimeSlot.AFTERNOON)
                .build();
        orderService.placeOrder(delivered);
        delivered.dispatch();
        delivered.deliver();
    }
}
