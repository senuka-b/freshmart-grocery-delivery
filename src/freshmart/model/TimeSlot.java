package freshmart.model;

public enum TimeSlot {
    MORNING("08:00 - 11:00"),
    LATE_MORNING("11:00 - 14:00"),
    AFTERNOON("14:00 - 17:00"),
    EVENING("17:00 - 20:00");

    private final String label;

    TimeSlot(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
