package delivery;

// Позиция: товар и количество. Инвариант: количество > 0
public record OrderItem(Product product, int quantity) {

    public OrderItem {
        if (product == null) {
            throw new IllegalArgumentException("В позиции должен быть товар");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException(product + ": количество должно быть больше нуля");
        }
    }

    OrderItem plus(int extra) {
        return new OrderItem(product, quantity + extra);
    }

    @Override
    public String toString() {return product + " x" + quantity;}
}
