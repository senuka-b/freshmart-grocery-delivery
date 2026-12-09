package freshmart.state;

import freshmart.model.FreshMartException;
import freshmart.model.Order;

public class DeliveredState implements OrderState {
    @Override
    public void dispatch(Order order) throws FreshMartException {
        throw new FreshMartException("Order " + order.getOrderId() + " is already Delivered, so it can't be dispatched.");
    }

    @Override
    public void deliver(Order order) throws FreshMartException {
        throw new FreshMartException("Order " + order.getOrderId() + " is already Delivered.");
    }

    @Override
    public void cancel(Order order) throws FreshMartException {
        throw new FreshMartException("Order " + order.getOrderId() + " is already Delivered, so it can't be cancelled.");
    }

    @Override
    public String getStatusName() {
        return "Delivered";
    }

    @Override
    public boolean isBillable() {
        return true;
    }
}
