import delivery.Clock;
import delivery.Courier;
import delivery.DeliveryService;
import delivery.Order;
import delivery.OrderItem;
import delivery.OrderStatus;
import delivery.Picker;
import delivery.Point;
import delivery.Product;
import delivery.Supplier;
import delivery.User;
import delivery.Warehouse;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Clock clock = new Clock(Clock.at(1, 9, 0));
        Product milk = new Product(1, "молоко");
        Product bread = new Product(2, "хлеб");
        Product eggs = new Product(3, "яйца");
        Product caviar = new Product(4, "икра");

        Supplier supplier = new Supplier("ООО Ферма",
                new OrderItem(milk, 50), new OrderItem(bread, 30), new OrderItem(eggs, 5));
        Warehouse warehouse = new Warehouse("Склад-1", new Point(10, 14), clock);
        DeliveryService service = new DeliveryService("Самокат", clock, warehouse);

        System.out.println("=== 1-2. Поставка ===");
        List<OrderItem> shipment = warehouse.orderSupply(supplier,
                new OrderItem(milk, 20), new OrderItem(bread, 10), new OrderItem(eggs, 10));
        check(shipment.equals(List.of(new OrderItem(milk, 20), new OrderItem(bread, 10), new OrderItem(eggs, 5))),
                "поставщик привозит столько, сколько есть");
        check(warehouse.getStock().equals(Map.of(milk, 20, bread, 10, eggs, 5)), "склад пополнил остатки");

        System.out.println("\n=== 3. Смены ===");
        Picker anna = new Picker("Анна");
        Courier boris = new Courier("Борис");
        Courier vlad = new Courier("Влад");
        warehouse.assignShift(anna, 8);
        warehouse.assignShift(boris, 8);
        warehouse.assignShift(vlad, 4);

        System.out.println("\n=== 4-5. Регистрация и заказы ===");
        User alice = service.registerUser("Алиса", 10, 10);     // 4 у.е. от склада
        User bob = service.registerUser("Боб", 13, 18);          // 5 у.е. от склада
        Order order1 = alice.makeOrder().add(milk, 2).add(bread, 1).add(caviar, 1);
        Order order2 = bob.makeOrder().add(eggs, 3);
        check(service.submit(order1) && service.submit(order2), "заказы приняты");
        check(order1.getItems().equals(List.of(new OrderItem(milk, 2), new OrderItem(bread, 1))),
                "икры нет — её не добавили");
        check(warehouse.getStock().equals(Map.of(milk, 18, bread, 9, eggs, 2)), "остатки обновлены");

        System.out.println("\n=== 6-8. Сборка, доставка, возвращение ===");
        long start = Clock.at(1, 9, 0);
        // заказ 1: сборка 2 товаров — 90 с; путь 60 + 4 * 30 + 60 = 240 с; возврат 4 * 30 = 120 с
        check(order1.getPicking().picker() == anna && order1.getTrip().courier() == boris, "заказ 1: Анна и Борис");
        check(order1.getDeliveryTime() == start + 90 + 240, "заказ 1 доставят через 330 с");
        check(boris.getBusyUntil() == start + 330 + 120, "Борис свободен только после возвращения");
        // заказ 2: Анна освободится через 90 с, Борис занят — везёт Влад
        check(order2.getPicking().start() == start + 90 && order2.getTrip().courier() == vlad, "заказ 2: Влад");
        check(order2.getDeliveryTime() == start + 90 + 45 + 60 + 5 * 30 + 60, "заказ 2: время доставки");

        check(order1.statusAt(start) == OrderStatus.PICKING, "в 9:00 заказ собирается");
        check(order1.statusAt(start + 100) == OrderStatus.DELIVERING, "в 9:01:40 заказ в пути");
        check(order1.statusAt(start + 330) == OrderStatus.DELIVERED, "в 9:05:30 заказ доставлен");
        for (long moment : new long[] {start, start + 100, start + 330}) {
            System.out.println("Заказ " + order1 + " в " + Clock.format(moment) + ": " + order1.statusAt(moment));
        }

        System.out.println("\n=== Товара нет совсем ===");
        Order order3 = alice.makeOrder().add(caviar, 1);
        check(!service.submit(order3) && order3.statusAt(clock.getNow()) == OrderStatus.REJECTED, "заказ отклонён");

        System.out.println("\n=== 9. Конец смены и оплата ===");
        service.waitUntil(Clock.at(1, 17, 0));
        check(vlad.getBalance() == 4 * 300, "Влад получил 1200 р");
        check(anna.getBalance() == 8 * 300 && boris.getBalance() == 8 * 300, "Анна и Борис получили по 2400 р");
        check(warehouse.getPickers().isEmpty() && warehouse.getCouriers().isEmpty(), "все ушли со смены");
        check(!service.submit(bob.makeOrder().add(milk, 1)), "без работников заказ не принимается");
        warehouse.assignShift(anna, 2);                              // после смены можно взять новую

        System.out.println("\n=== Инварианты и инкапсуляция ===");
        warehouse.getStock().put(caviar, 100);                       // меняем копию, а не склад
        check(warehouse.stockOf(caviar) == 0, "остатки склада нельзя изменить снаружи");
        expectError(IllegalStateException.class, () -> warehouse.assignShift(anna, 2));
        expectError(IllegalStateException.class, () -> order1.add(milk, 1));
        expectError(IllegalStateException.class, () -> service.submit(order1));
        expectError(IllegalStateException.class, () -> service.submit(alice.makeOrder()));
        expectError(IllegalStateException.class, () -> order3.getDeliveryTime());
        expectError(IllegalArgumentException.class, () -> alice.makeOrder().add(milk, 0));
        expectError(IllegalArgumentException.class, () -> warehouse.assignShift(new Courier("Глеб"), 20));
        expectError(IllegalArgumentException.class, () -> service.registerUser("Глеб", 0, 50));
        expectError(IllegalArgumentException.class, () -> service.waitUntil(Clock.at(1, 8, 0)));
        expectError(IllegalArgumentException.class, () -> new Product(0, "вода"));

        System.out.println("\nЗадание 1: все проверки пройдены");
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("Проверка не пройдена: " + description);
        }
    }

    // Проверка, что объект не дал нарушить свои правила
    private static void expectError(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (!type.isInstance(e)) {
                throw e;
            }
            System.out.println("Ошибка: " + e.getMessage());
            return;
        }
        throw new AssertionError("Ожидалась ошибка " + type.getSimpleName());
    }
}
