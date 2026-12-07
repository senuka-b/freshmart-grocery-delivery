package freshmart.decorator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public abstract class BillDecorator implements Bill {
    protected final Bill inner;

    protected BillDecorator(Bill inner) {
        this.inner = inner;
    }

    // what this layer adds to (or takes off) the wrapped bill
    public abstract BigDecimal getAdjustment();

    protected abstract List<String> getOwnLines();

    @Override
    public BigDecimal getAmount() {
        return inner.getAmount().add(getAdjustment());
    }

    @Override
    public List<String> getLines() {
        List<String> lines = new ArrayList<>(inner.getLines());
        lines.addAll(getOwnLines());
        return lines;
    }
}
