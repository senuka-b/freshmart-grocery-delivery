package freshmart.service;

import java.util.ArrayList;
import java.util.List;

public class OrderException extends Exception {
    private static final long serialVersionUID = 1L;

    private final ArrayList<String> messages;

    public OrderException(String message) {
        super(message);
        this.messages = new ArrayList<>(List.of(message));
    }

    public OrderException(List<String> messages) {
        super(String.join(" ", messages));
        this.messages = new ArrayList<>(messages);
    }

    public List<String> getMessages() {
        return messages;
    }
}
