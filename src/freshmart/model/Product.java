package freshmart.model;

import java.math.BigDecimal;

public class Product {
    private final String productId;
    private String name;
    private Category category;
    private BigDecimal unitPrice;
    private int stockQuantity;
    private StockStatus stockStatus;

    public Product(String productId, String name, Category category, BigDecimal unitPrice, int stockQuantity) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
        this.stockStatus = StockStatus.fromQuantity(stockQuantity);
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public StockStatus getStockStatus() {
        return stockStatus;
    }

    // changing the quantity always recalculates the status
    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
        this.stockStatus = StockStatus.fromQuantity(stockQuantity);
    }

    // admin can override the status by hand, quantity stays as it is
    public void setStockStatus(StockStatus stockStatus) {
        this.stockStatus = stockStatus;
    }

    public void reduceStock(int quantity) {
        setStockQuantity(stockQuantity - quantity);
    }

    public void addStock(int quantity) {
        setStockQuantity(stockQuantity + quantity);
    }

    public boolean isInStock() {
        return stockStatus == StockStatus.IN_STOCK;
    }
}
