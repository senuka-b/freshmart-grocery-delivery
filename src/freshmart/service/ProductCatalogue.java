package freshmart.service;

import freshmart.model.Category;
import freshmart.model.FreshMartException;
import freshmart.model.Product;
import freshmart.model.StockStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProductCatalogue {
    private static final Comparator<Product> BY_NAME = Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER);

    // keyed by product ID so an ID search is a single lookup
    private final Map<String, Product> products = new LinkedHashMap<>();
    private int nextNumber = 1;

    public Product add(String name, Category category, BigDecimal unitPrice, int stockQuantity) throws FreshMartException {
        checkDetails(name, unitPrice, stockQuantity);
        String productId = String.format("P%03d", nextNumber++);
        Product product = new Product(productId, name.trim(), category, unitPrice, stockQuantity);
        products.put(productId, product);
        return product;
    }

    public void update(Product product, String name, Category category, BigDecimal unitPrice) throws FreshMartException {
        checkDetails(name, unitPrice, 0);
        product.setName(name.trim());
        product.setCategory(category);
        product.setUnitPrice(unitPrice);
    }

    public void remove(String productId) throws FreshMartException {
        if (products.remove(productId.toUpperCase()) == null) {
            throw new FreshMartException("No product with ID " + productId + ".");
        }
    }

    public void updateStock(Product product, int quantity) throws FreshMartException {
        if (quantity < 0) {
            throw new FreshMartException("Stock quantity can't be negative.");
        }
        product.setStockQuantity(quantity);
    }

    public void setStatus(Product product, StockStatus status) {
        product.setStockStatus(status);
    }

    public Product searchById(String productId) {
        return products.get(productId.trim().toUpperCase());
    }

    public List<Product> searchByName(String text) {
        String needle = text.trim().toLowerCase(Locale.ROOT);
        List<Product> found = new ArrayList<>();
        for (Product product : products.values()) {
            if (product.getName().toLowerCase(Locale.ROOT).contains(needle)) {
                found.add(product);
            }
        }
        found.sort(BY_NAME);
        return found;
    }

    public List<Product> getByCategory(Category category) {
        List<Product> found = new ArrayList<>();
        for (Product product : products.values()) {
            if (product.getCategory() == category) {
                found.add(product);
            }
        }
        found.sort(BY_NAME);
        return found;
    }

    public Map<Category, List<Product>> getGroupedByCategory() {
        Map<Category, List<Product>> grouped = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            grouped.put(category, getByCategory(category));
        }
        return grouped;
    }

    private void checkDetails(String name, BigDecimal unitPrice, int stockQuantity) throws FreshMartException {
        List<String> problems = new ArrayList<>();
        if (name == null || name.isBlank()) {
            problems.add("Product name can't be empty.");
        }
        if (unitPrice == null || unitPrice.signum() <= 0) {
            problems.add("Unit price must be more than zero.");
        }
        if (stockQuantity < 0) {
            problems.add("Stock quantity can't be negative.");
        }
        if (!problems.isEmpty()) {
            throw new FreshMartException(problems);
        }
    }
}
