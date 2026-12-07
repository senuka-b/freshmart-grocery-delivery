package freshmart.observer;

public interface OrderSubject {
    void attach(OrderObserver observer);

    void detach(OrderObserver observer);

    void notifyObservers(String oldStatus, String newStatus);
}
