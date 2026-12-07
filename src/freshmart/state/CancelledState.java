package freshmart.state;

import freshmart.model.Order;
import freshmart.service.OrderException;

public class CancelledState implements OrderState {
    @Override
    public void dispatch(Order order) throws OrderException {
        throw new OrderException("Order " + order.getOrderId() + " is Cancelled, so it can't be dispatched.");
    }

    @Override
    public void deliver(Order order) throws OrderException {
        throw new OrderException("Order " + order.getOrderId() + " is Cancelled, so it can't be delivered.");
    }

    @Override
    public void cancel(Order order) throws OrderException {
        throw new OrderException("Order " + order.getOrderId() + " is already Cancelled.");
    }

    @Override
    public String getStatusName() {
        return "Cancelled";
    }

    @Override
    public boolean isBillable() {
        return false;
    }
}
