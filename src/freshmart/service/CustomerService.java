package freshmart.service;

import freshmart.model.Customer;
import freshmart.model.FreshMartException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class CustomerService {
    // old NIC is 9 digits and V or X, new NIC is 12 digits
    private static final Pattern NIC_PATTERN = Pattern.compile("\\d{9}[VX]|\\d{12}");
    private static final Pattern NAME_PATTERN = Pattern.compile("[A-Za-z][A-Za-z .]*");
    private static final Pattern CONTACT_PATTERN = Pattern.compile("0\\d{9}");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[\\w.+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+");

    // keyed by NIC, the unique login
    private final Map<String, Customer> customers = new HashMap<>();

    public Customer register(String nic, String name, String contact, String address, String email)
            throws FreshMartException {
        String cleanNic = nic.trim().toUpperCase();
        List<String> problems = checkDetails(name, contact, address, email);
        if (!NIC_PATTERN.matcher(cleanNic).matches()) {
            problems.add("NIC must be 9 digits followed by V or X, or 12 digits.");
        } else if (customers.containsKey(cleanNic)) {
            problems.add("A customer with NIC " + cleanNic + " is already registered.");
        }
        if (!problems.isEmpty()) {
            throw new FreshMartException(problems);
        }
        Customer customer = new Customer(cleanNic, name.trim(), contact.trim(), address.trim(), email.trim());
        customers.put(cleanNic, customer);
        return customer;
    }

    public void update(Customer customer, String name, String contact, String address, String email)
            throws FreshMartException {
        List<String> problems = checkDetails(name, contact, address, email);
        if (!problems.isEmpty()) {
            throw new FreshMartException(problems);
        }
        customer.setName(name.trim());
        customer.setContact(contact.trim());
        customer.setDeliveryAddress(address.trim());
        customer.setEmail(email.trim());
    }

    public Customer findByNic(String nic) {
        return customers.get(nic.trim().toUpperCase());
    }

    private List<String> checkDetails(String name, String contact, String address, String email) {
        List<String> problems = new ArrayList<>();
        if (!NAME_PATTERN.matcher(name.trim()).matches()) {
            problems.add("Name can only have letters, spaces and dots.");
        }
        if (!CONTACT_PATTERN.matcher(contact.trim()).matches()) {
            problems.add("Contact number must be 10 digits starting with 0.");
        }
        if (address.isBlank()) {
            problems.add("Delivery address can't be empty.");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            problems.add("Please enter an email address like name@mail.com.");
        }
        return problems;
    }
}
