package delivery;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Заказ сам контролирует переходы: изменить, принять или отклонить можно только новый заказ.
// Принимает и отклоняет заказ только склад/сервис (методы package-private).
public final class Order {
    private static int nextId = 1;

    private final int id;
    private final User user;
    private final Map<Product, OrderItem> requested = new LinkedHashMap<>();
    private List<OrderItem> items = List.of();
    private OrderStatus status = OrderStatus.CREATED;
    private PickingTask picking;
    private CourierTrip trip;

    Order(User user) {
        if (user == null) {
            throw new IllegalArgumentException("У заказа должен быть пользователь");
        }
        this.id = nextId++;
        this.user = user;
    }

    public Order add(Product product, int quantity) {
        requireCreated("изменить");
        OrderItem item = new OrderItem(product, quantity);
        requested.merge(product, item, (old, added) -> old.plus(added.quantity()));
        return this;
    }

    void accept(List<OrderItem> items, PickingTask picking, CourierTrip trip) {
        requireCreated("принять");
        if (items.isEmpty() || picking == null || trip == null) {
            throw new IllegalArgumentException(this + ": нужны товары, сборка и доставка");
        }
        if (trip.pickupAt() < picking.end()) {
            throw new IllegalArgumentException(this + ": курьер не может забрать заказ до конца сборки");
        }
        this.items = List.copyOf(items);
        this.picking = picking;
        this.trip = trip;
        status = OrderStatus.ACCEPTED;
    }

    void reject() {
        requireCreated("отклонить");
        status = OrderStatus.REJECTED;
    }

    // После приёма статус определяется временем
    public OrderStatus statusAt(long now) {
        if (status != OrderStatus.ACCEPTED) {
            return status;
        }
        if (now < picking.start()) {
            return OrderStatus.ACCEPTED;
        }
        if (now < picking.end()) {
            return OrderStatus.PICKING;
        }
        if (now < trip.pickupAt()) {
            return OrderStatus.READY;
        }
        if (now < trip.deliveredAt()) {
            return OrderStatus.DELIVERING;
        }
        return OrderStatus.DELIVERED;
    }

    public long getDeliveryTime() {
        if (status != OrderStatus.ACCEPTED) {
            throw new IllegalStateException("Заказ " + this + " не принят, времени доставки нет");
        }
        return trip.deliveredAt();
    }

    // Отправить в сервис можно только новый и непустой заказ
    void checkCanSubmit() {
        requireCreated("отправить");
        if (requested.isEmpty()) {
            throw new IllegalStateException("Заказ " + this + " пуст");
        }
    }

    private void requireCreated(String action) {
        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException("Заказ " + this + " нельзя " + action + ": он уже " + status);
        }
    }

    public User getUser() {return user;}

    public List<OrderItem> getRequested() {return new ArrayList<>(requested.values());}

    public List<OrderItem> getItems() {return items;}

    public PickingTask getPicking() {return picking;}

    public CourierTrip getTrip() {return trip;}

    @Override
    public String toString() {return "#" + id;}
}
