package freshmart.service;

import freshmart.builder.OrderBuilder;
import freshmart.model.Customer;
import freshmart.model.Order;
import freshmart.model.OrderLine;
import freshmart.observer.SmsNotifier;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderService {
    private static final int FIRST_ORDER_NUMBER = 1001;

    private final Clock clock;
    private final SmsNotifier smsNotifier;
    private final Map<String, Order> orders = new LinkedHashMap<>();
    // history per customer NIC
    private final Map<String, List<Order>> history = new HashMap<>();

    public OrderService(Clock clock, SmsNotifier smsNotifier) {
        this.clock = clock;
        this.smsNotifier = smsNotifier;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public String nextOrderId() {
        return "ORD" + (FIRST_ORDER_NUMBER + orders.size());
    }

    public OrderBuilder newBuilder() {
        return new OrderBuilder(clock, nextOrderId());
    }

    // takes the stock, attaches the observers and announces the new order
    public void placeOrder(Order order) {
        for (OrderLine line : order.getLines()) {
            line.getProduct().reduceStock(line.getQuantity());
        }
        order.attach(order.getCustomer());
        order.attach(smsNotifier);
        orders.put(order.getOrderId(), order);
        history.computeIfAbsent(order.getCustomer().getNic(), nic -> new ArrayList<>()).add(order);
        order.notifyObservers(null, order.getStatus());
    }

    public Order findOrder(String orderId) throws OrderException {
        Order order = orders.get(orderId.trim().toUpperCase());
        if (order == null) {
            throw new OrderException("No order with ID " + orderId.trim() + ".");
        }
        return order;
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }

    public List<Order> getOrdersFor(Customer customer) {
        return history.getOrDefault(customer.getNic(), List.of());
    }

    public void cancelOrder(Customer customer, String orderId) throws OrderException {
        Order order = findOrder(orderId);
        if (order.getCustomer() != customer) {
            throw new OrderException("No order with ID " + orderId.trim() + " in your history.");
        }
        order.cancel();
        for (OrderLine line : order.getLines()) {
            line.getProduct().addStock(line.getQuantity());
        }
    }

    public void dispatchOrder(String orderId) throws OrderException {
        findOrder(orderId).dispatch();
    }

    public void deliverOrder(String orderId) throws OrderException {
        findOrder(orderId).deliver();
    }
}
