package freshmart.model;

import freshmart.util.Money;

import java.math.BigDecimal;

// name, category and price are copied so later product edits do not change old orders
public class OrderLine {
    private final Product product;
    private final String productId;
    private final String productName;
    private final Category category;
    private final BigDecimal unitPrice;
    private final int quantity;

    public OrderLine(Product product, int quantity) {
        this.product = product;
        this.productId = product.getProductId();
        this.productName = product.getName();
        this.category = product.getCategory();
        this.unitPrice = product.getUnitPrice();
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getLineTotal() {
        return Money.round(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }
}
