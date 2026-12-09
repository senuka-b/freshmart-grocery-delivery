package freshmart.ui;

import freshmart.model.Category;
import freshmart.model.FreshMartException;
import freshmart.model.Product;
import freshmart.model.StockStatus;
import freshmart.service.OrderService;
import freshmart.service.ProductCatalogue;
import freshmart.util.Money;

import java.math.BigDecimal;

public class AdminMenu extends Menu {
    private final ProductCatalogue catalogue;
    private final OrderService orderService;

    public AdminMenu(ConsoleInput input, ProductCatalogue catalogue, OrderService orderService) {
        super(input);
        this.catalogue = catalogue;
        this.orderService = orderService;
    }

    @Override
    protected String getTitle() {
        return "ADMINISTRATOR MENU";
    }

    @Override
    protected String[] getOptions() {
        return new String[]{
                "Add product", "Update product", "Remove product", "Update stock quantity",
                "Set stock status", "View inventory by category", "View all orders",
                "Dispatch order", "Mark order as delivered"
        };
    }

    @Override
    protected String getBackLabel() {
        return "Log out";
    }

    @Override
    protected boolean handleOption(int option) throws FreshMartException {
        switch (option) {
            case 1 -> addProduct();
            case 2 -> updateProduct();
            case 3 -> removeProduct();
            case 4 -> updateStock();
            case 5 -> setStatus();
            case 6 -> Display.printInventory(catalogue.getGroupedByCategory());
            case 7 -> viewOrders();
            case 8 -> dispatchOrder();
            case 9 -> deliverOrder();
            default -> {
                return false;
            }
        }
        return true;
    }

    private void addProduct() throws FreshMartException {
        String name = input.readText("Product name: ");
        Category category = chooseCategory("Category");
        BigDecimal price = input.readPrice("Unit price (LKR): ");
        int quantity = input.readInt("Stock quantity: ", 0, 100000);
        Product product = catalogue.add(name, category, price, quantity);
        System.out.println("\nProduct " + product.getProductId() + " added: " + product.getName() + ", "
                + Money.format(product.getUnitPrice()) + ", " + product.getStockQuantity() + " units ("
                + product.getStockStatus().getDisplayName() + ").");
    }

    private void updateProduct() throws FreshMartException {
        Product product = askProduct("Product ID to update: ");
        System.out.println("Current: " + product.getName() + ", " + product.getCategory().getDisplayName()
                + ", " + Money.format(product.getUnitPrice()));
        String name = input.readOptionalText("New name (Enter to keep): ");
        printCategories();
        Integer categoryNumber = input.readOptionalInt("New category 1-4 (Enter to keep): ", 1, Category.values().length);
        BigDecimal price = input.readOptionalPrice("New unit price (Enter to keep): ");
        catalogue.update(product,
                name.isEmpty() ? product.getName() : name,
                categoryNumber == null ? product.getCategory() : Category.values()[categoryNumber - 1],
                price == null ? product.getUnitPrice() : price);
        System.out.println("\nProduct " + product.getProductId() + " updated: " + product.getName() + ", "
                + product.getCategory().getDisplayName() + ", " + Money.format(product.getUnitPrice()));
    }

    private void removeProduct() throws FreshMartException {
        Product product = askProduct("Product ID to remove: ");
        if (input.confirm("Remove " + product.getName() + "?")) {
            catalogue.remove(product.getProductId());
            System.out.println("\nProduct " + product.getProductId() + " removed.");
        } else {
            System.out.println("\nNothing removed.");
        }
    }

    private void updateStock() throws FreshMartException {
        Product product = askProduct("Product ID: ");
        System.out.println("Current stock: " + product.getStockQuantity() + " ("
                + product.getStockStatus().getDisplayName() + ")");
        int quantity = input.readInt("New stock quantity: ", 0, 100000);
        StockStatus before = product.getStockStatus();
        catalogue.updateStock(product, quantity);
        System.out.println("\nStock for " + product.getProductId() + " is now " + quantity + ". Status: "
                + before.getDisplayName() + " -> " + product.getStockStatus().getDisplayName());
    }

    private void setStatus() throws FreshMartException {
        Product product = askProduct("Product ID: ");
        System.out.println("Current status: " + product.getStockStatus().getDisplayName());
        StockStatus[] statuses = StockStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            System.out.println("  " + (i + 1) + ". " + statuses[i].getDisplayName());
        }
        int choice = input.readInt("New status: ", 1, statuses.length);
        catalogue.setStatus(product, statuses[choice - 1]);
        System.out.println("\nStatus of " + product.getProductId() + " set to "
                + product.getStockStatus().getDisplayName() + ".");
    }

    private void viewOrders() throws FreshMartException {
        if (orderService.getAllOrders().isEmpty()) {
            throw new FreshMartException("There are no orders yet.");
        }
        System.out.println();
        Display.printOrders(orderService.getAllOrders());
    }

    private void dispatchOrder() throws FreshMartException {
        String orderId = input.readText("Order ID to dispatch: ");
        System.out.println();
        orderService.dispatchOrder(orderId);
    }

    private void deliverOrder() throws FreshMartException {
        String orderId = input.readText("Order ID to mark as delivered: ");
        System.out.println();
        orderService.deliverOrder(orderId);
    }

    private Product askProduct(String prompt) throws FreshMartException {
        String productId = input.readText(prompt);
        Product product = catalogue.searchById(productId);
        if (product == null) {
            throw new FreshMartException("No product with ID " + productId + ".");
        }
        return product;
    }

    private void printCategories() {
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            System.out.println("  " + (i + 1) + ". " + categories[i].getDisplayName());
        }
    }

    private Category chooseCategory(String title) {
        printCategories();
        return Category.values()[input.readInt(title + " (1-" + Category.values().length + "): ", 1, Category.values().length) - 1];
    }
}
