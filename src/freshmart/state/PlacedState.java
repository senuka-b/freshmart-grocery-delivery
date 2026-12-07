package freshmart.state;

import freshmart.model.Order;
import freshmart.service.OrderException;

public class PlacedState implements OrderState {
    @Override
    public void dispatch(Order order) {
        order.changeState(new OutForDeliveryState());
    }

    @Override
    public void deliver(Order order) throws OrderException {
        throw new OrderException("Order " + order.getOrderId()
                + " is still Placed, so it can't be delivered. Dispatch it first.");
    }

    // the only state where a customer can still cancel
    @Override
    public void cancel(Order order) {
        order.changeState(new CancelledState());
    }

    @Override
    public String getStatusName() {
        return "Placed";
    }

    @Override
    public boolean isBillable() {
        return true;
    }
}
