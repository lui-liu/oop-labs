package delivery;

public final class DeliveryService {
    private final String name;
    private final Clock clock;
    private final Warehouse warehouse;

    public DeliveryService(String name, Clock clock, Warehouse warehouse) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название сервиса не может быть пустым");
        }
        if (clock == null || warehouse == null) {
            throw new IllegalArgumentException(name + ": нужны часы и склад");
        }
        this.name = name;
        this.clock = clock;
        this.warehouse = warehouse;
    }

    // 4. Регистрация пользователя с адресом
    public User registerUser(String userName, int x, int y) {
        return new User(userName, new Point(x, y));
    }

    // 5. Отправить заказ на склад
    public boolean submit(Order order) {
        order.checkCanSubmit();
        if (!warehouse.accept(order)) {
            order.reject();
            System.out.println(name + ": заказ " + order + " отклонён: нет товара или свободных работников");
            return false;
        }
        System.out.println(name + ": заказ " + order + " будет доставлен к " + Clock.format(order.getDeliveryTime()));
        return true;
    }

    // Ход времени: в конце смены работники получают оплату
    public void waitUntil(long moment) {
        clock.advanceTo(moment);
        warehouse.endShifts();
    }
}
