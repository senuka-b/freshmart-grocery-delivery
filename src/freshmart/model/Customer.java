package freshmart.model;

import freshmart.observer.OrderObserver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// the customer is one of the observers of its own orders
public class Customer extends User implements OrderObserver {
    private final String nic;
    private String deliveryAddress;
    private final List<String> inbox = new ArrayList<>();

    public Customer(String nic, String name, String contact, String deliveryAddress, String email) {
        super(name, email, contact);
        this.nic = nic;
        this.deliveryAddress = deliveryAddress;
    }

    public String getNic() {
        return nic;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public List<String> getInbox() {
        return Collections.unmodifiableList(inbox);
    }

    @Override
    public void orderStatusChanged(Order order, String oldStatus, String newStatus) {
        String message = order.describeChange(oldStatus, newStatus);
        inbox.add(message);
        System.out.println("  [Email to " + getEmail() + "] " + message);
    }
}
