package freshmart.state;

import freshmart.model.Order;
import freshmart.service.OrderException;

public interface OrderState {
    void dispatch(Order order) throws OrderException;

    void deliver(Order order) throws OrderException;

    void cancel(Order order) throws OrderException;

    String getStatusName();

    boolean canCancel();
}
