package freshmart.observer;

import freshmart.model.Order;

public interface OrderObserver {
    void orderStatusChanged(Order order, String oldStatus, String newStatus);
}
