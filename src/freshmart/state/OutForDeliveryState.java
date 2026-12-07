package freshmart.state;

import freshmart.model.Order;
import freshmart.service.OrderException;

public class OutForDeliveryState implements OrderState {
    @Override
    public void dispatch(Order order) throws OrderException {
        throw new OrderException("Order " + order.getOrderId() + " is already Out for Delivery.");
    }

    @Override
    public void deliver(Order order) {
        order.changeState(new DeliveredState());
    }

    @Override
    public void cancel(Order order) throws OrderException {
        throw new OrderException("Order " + order.getOrderId()
                + " is already Out for Delivery, so it can't be cancelled.");
    }

    @Override
    public String getStatusName() {
        return "Out for Delivery";
    }

    @Override
    public boolean canCancel() {
        return false;
    }
}
