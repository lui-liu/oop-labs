package delivery;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Остатки товаров склада или поставщика. Инвариант: остаток не меньше нуля
final class Stock {
    private final Map<Product, Integer> quantities = new LinkedHashMap<>();

    int quantityOf(Product product) {
        return quantities.getOrDefault(product, 0);
    }

    void add(OrderItem item) {
        quantities.put(item.product(), quantityOf(item.product()) + item.quantity());
    }

    void take(OrderItem item) {
        int left = quantityOf(item.product());
        if (item.quantity() > left) {
            throw new IllegalStateException("Не хватает товара " + item.product()
                    + ": нужно " + item.quantity() + ", есть " + left);
        }
        quantities.put(item.product(), left - item.quantity());
    }

    // Та часть запроса, которая есть в наличии: если товара не хватает, берём сколько есть
    List<OrderItem> availablePart(List<OrderItem> requested) {
        List<OrderItem> available = new ArrayList<>();
        for (OrderItem item : requested) {
            int count = Math.min(item.quantity(), quantityOf(item.product()));
            if (count > 0) {
                available.add(new OrderItem(item.product(), count));
            }
        }
        return available;
    }

    Map<Product, Integer> snapshot() {
        return new LinkedHashMap<>(quantities);
    }
}
