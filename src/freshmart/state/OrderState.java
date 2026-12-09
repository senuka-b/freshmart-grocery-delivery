package freshmart.state;

import freshmart.model.FreshMartException;
import freshmart.model.Order;

public interface OrderState {
    void dispatch(Order order) throws FreshMartException;

    void deliver(Order order) throws FreshMartException;

    void cancel(Order order) throws FreshMartException;

    String getStatusName();

    // a cancelled order has nothing to pay
    boolean isBillable();
}
