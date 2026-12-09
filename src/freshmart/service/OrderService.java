package freshmart.service;

import freshmart.builder.OrderBuilder;
import freshmart.model.Customer;
import freshmart.model.FreshMartException;
import freshmart.model.Order;
import freshmart.model.OrderLine;
import freshmart.observer.OrderObserver;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderService {
    private static final int FIRST_ORDER_NUMBER = 1001;

    private final Clock clock;
    private final List<OrderObserver> notifiers = new ArrayList<>();
    private final Map<String, Order> orders = new LinkedHashMap<>();
    // history per customer NIC
    private final Map<String, List<Order>> history = new HashMap<>();

    public OrderService(Clock clock) {
        this.clock = clock;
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
        for (OrderObserver notifier : notifiers) {
            order.attach(notifier);
        }
        orders.put(order.getOrderId(), order);
        history.computeIfAbsent(order.getCustomer().getNic(), nic -> new ArrayList<>()).add(order);
        order.notifyObservers(null, order.getStatus());
    }

    // also reaches orders that already exist, so the sample orders can be seeded quietly first
    public void addNotifier(OrderObserver notifier) {
        notifiers.add(notifier);
        for (Order order : orders.values()) {
            order.attach(notifier);
        }
    }

    public Order findOrder(String orderId) throws FreshMartException {
        Order order = orders.get(orderId.trim().toUpperCase());
        if (order == null) {
            throw new FreshMartException("No order with ID " + orderId.trim() + ".");
        }
        return order;
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }

    public List<Order> getOrdersFor(Customer customer) {
        return Collections.unmodifiableList(history.getOrDefault(customer.getNic(), List.of()));
    }

    public void cancelOrder(Customer customer, String orderId) throws FreshMartException {
        Order order = findOrder(orderId);
        if (order.getCustomer() != customer) {
            throw new FreshMartException("No order with ID " + orderId.trim() + " in your history.");
        }
        order.cancel();
        for (OrderLine line : order.getLines()) {
            line.getProduct().addStock(line.getQuantity());
        }
    }

    public void dispatchOrder(String orderId) throws FreshMartException {
        findOrder(orderId).dispatch();
    }

    public void deliverOrder(String orderId) throws FreshMartException {
        findOrder(orderId).deliver();
    }
}
