package freshmart.ui;

import freshmart.model.FreshMartException;

// template method: run() loops, subclasses only fill in handleOption
public abstract class Menu {
    private static final int COLUMN_WIDTH = 44;

    protected final ConsoleInput input;

    protected Menu(ConsoleInput input) {
        this.input = input;
    }

    protected abstract String getTitle();

    // options 1..n, option 0 is added by run()
    protected abstract String[] getOptions();

    protected abstract String getBackLabel();

    // returns false when the user picks 0
    protected abstract boolean handleOption(int option) throws FreshMartException;

    public final void run() {
        boolean running = true;
        while (running) {
            printHeader(getTitle());
            printOptions();
            int option = input.readInt("Choose an option: ", 0, getOptions().length);
            try {
                running = handleOption(option);
            } catch (FreshMartException e) {
                Display.printProblems(e);
            }
        }
    }

    // two columns so a long menu stays short on screen
    private void printOptions() {
        String[] options = getOptions();
        String[] labels = new String[options.length + 1];
        for (int i = 0; i < options.length; i++) {
            labels[i] = (i + 1) + ". " + options[i];
        }
        labels[options.length] = "0. " + getBackLabel();
        int rows = (labels.length + 1) / 2;
        for (int row = 0; row < rows; row++) {
            String right = row + rows < labels.length ? labels[row + rows] : "";
            System.out.printf("  %-" + COLUMN_WIDTH + "s%s%n", labels[row], right);
        }
    }

    protected static void printHeader(String title) {
        String start = "=== " + title + " ";
        System.out.println("\n" + start + "=".repeat(Display.WIDTH - start.length()));
    }
}
