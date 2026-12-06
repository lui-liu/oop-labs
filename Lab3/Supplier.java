package delivery;

import java.util.List;

public final class Supplier {
    private final String name;
    private final Stock stock = new Stock();

    public Supplier(String name, OrderItem... catalog) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название поставщика не может быть пустым");
        }
        this.name = name;
        for (OrderItem item : catalog) {
            stock.add(item);
        }
    }

    // Привозит столько, сколько есть
    List<OrderItem> ship(List<OrderItem> request) {
        List<OrderItem> shipment = stock.availablePart(request);
        shipment.forEach(stock::take);
        return shipment;
    }

    public String getName() {return name;}
}
