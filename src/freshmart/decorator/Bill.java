package freshmart.decorator;

import java.math.BigDecimal;
import java.util.List;

public interface Bill {
    BigDecimal getAmount();

    List<String> getLines();
}
