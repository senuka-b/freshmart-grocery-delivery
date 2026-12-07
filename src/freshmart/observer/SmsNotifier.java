package freshmart.observer;

import freshmart.model.Order;

public class SmsNotifier implements OrderObserver {
    @Override
    public void orderStatusChanged(Order order, String oldStatus, String newStatus) {
        String number = order.getCustomer().getContact();
        System.out.println("  [SMS to " + number + "] " + order.describeChange(oldStatus, newStatus));
    }
}
