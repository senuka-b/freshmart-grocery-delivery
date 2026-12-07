package freshmart.observer;

import freshmart.model.Order;

public class EmailNotifier implements OrderObserver {
    @Override
    public void orderStatusChanged(Order order, String oldStatus, String newStatus) {
        String address = order.getCustomer().getEmail();
        System.out.println("  [Email to " + address + "] " + order.describeChange(oldStatus, newStatus));
    }
}
