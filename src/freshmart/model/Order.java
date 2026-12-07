package freshmart.model;

import freshmart.observer.OrderObserver;
import freshmart.observer.OrderSubject;
import freshmart.service.OrderException;
import freshmart.state.OrderState;
import freshmart.util.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Order implements OrderSubject {
    private final String orderId;
    private final Customer customer;
    private final List<OrderLine> lines;
    private final LocalDate deliveryDate;
    private final TimeSlot timeSlot;
    private final LocalDate placedOn;
    private final List<OrderObserver> observers = new ArrayList<>();
    private OrderState state;

    public Order(String orderId, Customer customer, List<OrderLine> lines, LocalDate deliveryDate,
                 TimeSlot timeSlot, LocalDate placedOn) {
        this.orderId = orderId;
        this.customer = customer;
        this.lines = List.copyOf(lines);
        this.deliveryDate = deliveryDate;
        this.timeSlot = timeSlot;
        this.placedOn = placedOn;
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public LocalDate getPlacedOn() {
        return placedOn;
    }

    public String getStatus() {
        return state.getStatusName();
    }

    public boolean isBillable() {
        return state.isBillable();
    }

    public BigDecimal getProductTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            total = total.add(line.getLineTotal());
        }
        return Money.round(total);
    }

    // the builder sets the first state without telling anyone
    public void setInitialState(OrderState initialState) {
        this.state = initialState;
    }

    public void dispatch() throws OrderException {
        state.dispatch(this);
    }

    public void deliver() throws OrderException {
        state.deliver(this);
    }

    public void cancel() throws OrderException {
        state.cancel(this);
    }

    // states call this, and every change goes out to the observers
    public void changeState(OrderState newState) {
        String oldStatus = state.getStatusName();
        this.state = newState;
        notifyObservers(oldStatus, newState.getStatusName());
    }

    @Override
    public void attach(OrderObserver observer) {
        observers.add(observer);
    }

    @Override
    public void detach(OrderObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String oldStatus, String newStatus) {
        for (OrderObserver observer : observers) {
            observer.orderStatusChanged(this, oldStatus, newStatus);
        }
    }

    // old status is null when the order has just been placed
    public String describeChange(String oldStatus, String newStatus) {
        if (oldStatus == null) {
            return "Order " + orderId + " has been placed for delivery on " + deliveryDate
                    + " (" + timeSlot.getLabel() + ").";
        }
        return "Order " + orderId + " status changed from " + oldStatus + " to " + newStatus + ".";
    }
}
