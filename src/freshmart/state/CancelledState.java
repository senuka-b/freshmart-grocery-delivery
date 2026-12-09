package freshmart.state;

import freshmart.model.FreshMartException;
import freshmart.model.Order;

public class CancelledState implements OrderState {
    @Override
    public void dispatch(Order order) throws FreshMartException {
        throw new FreshMartException("Order " + order.getOrderId() + " is Cancelled, so it can't be dispatched.");
    }

    @Override
    public void deliver(Order order) throws FreshMartException {
        throw new FreshMartException("Order " + order.getOrderId() + " is Cancelled, so it can't be delivered.");
    }

    @Override
    public void cancel(Order order) throws FreshMartException {
        throw new FreshMartException("Order " + order.getOrderId() + " is already Cancelled.");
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
