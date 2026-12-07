package freshmart.decorator;

import freshmart.model.Category;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface Bill {
    BigDecimal getAmount();

    // what each category is worth at this layer of the bill
    Map<Category, BigDecimal> getCategoryAmounts();

    List<String> getLines();
}
