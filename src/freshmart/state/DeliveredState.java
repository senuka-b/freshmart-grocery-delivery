package freshmart.state;

import freshmart.model.Order;
import freshmart.service.OrderException;

public class DeliveredState implements OrderState {
    @Override
    public void dispatch(Order order) throws OrderException {
        throw new OrderException("Order " + order.getOrderId() + " is already Delivered, so it can't be dispatched.");
    }

    @Override
    public void deliver(Order order) throws OrderException {
        throw new OrderException("Order " + order.getOrderId() + " is already Delivered.");
    }

    @Override
    public void cancel(Order order) throws OrderException {
        throw new OrderException("Order " + order.getOrderId() + " is already Delivered, so it can't be cancelled.");
    }

    @Override
    public String getStatusName() {
        return "Delivered";
    }

    @Override
    public boolean canCancel() {
        return false;
    }
}
