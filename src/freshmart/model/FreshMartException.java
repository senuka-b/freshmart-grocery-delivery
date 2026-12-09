package freshmart.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FreshMartException extends Exception {
    private static final long serialVersionUID = 1L;

    private final ArrayList<String> messages;

    public FreshMartException(String message) {
        super(message);
        this.messages = new ArrayList<>(List.of(message));
    }

    public FreshMartException(List<String> messages) {
        super(String.join(" ", messages));
        this.messages = new ArrayList<>(messages);
    }

    public List<String> getMessages() {
        return Collections.unmodifiableList(messages);
    }
}
