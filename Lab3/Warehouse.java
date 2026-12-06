package delivery;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Warehouse {
    private final String name;
    private final Point location;
    private final Clock clock;
    private final Stock stock = new Stock();
    private final List<Picker> pickers = new ArrayList<>();
    private final List<Courier> couriers = new ArrayList<>();

    public Warehouse(String name, Point location, Clock clock) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название склада не может быть пустым");
        }
        if (location == null || clock == null) {
            throw new IllegalArgumentException(name + ": нужны адрес и часы");
        }
        this.name = name;
        this.location = location;
        this.clock = clock;
    }

    // 1-2. Заказать товар у поставщика и пополнить остатки
    public List<OrderItem> orderSupply(Supplier supplier, OrderItem... request) {
        List<OrderItem> shipment = supplier.ship(List.of(request));
        shipment.forEach(stock::add);
        System.out.println(name + ": заказано у " + supplier.getName() + " " + List.of(request)
                + ", привезено " + shipment);
        return shipment;
    }

    // 3. Выдать работу на столько часов, сколько выбрал работник
    public void assignShift(Picker picker, int hours) {
        picker.startShift(clock.getNow(), hours);
        pickers.add(picker);
        printShiftStart(picker);
    }

    public void assignShift(Courier courier, int hours) {
        courier.startShift(clock.getNow(), hours);
        couriers.add(courier);
        printShiftStart(courier);
    }

    private void printShiftStart(Worker worker) {
        System.out.println(name + ": " + worker + " вышел на смену до " + Clock.format(worker.getShiftEnd()));
    }

    // 9. Отпустить тех, у кого закончилась смена, и выплатить им деньги
    void endShifts() {
        endShifts(pickers);
        endShifts(couriers);
    }

    private void endShifts(List<? extends Worker> workers) {
        for (Worker worker : new ArrayList<>(workers)) {
            if (worker.getShiftEnd() <= clock.getNow()) {
                int payment = worker.finishShift(clock.getNow());
                workers.remove(worker);
                System.out.println(name + ": " + worker + " закончил смену и получил " + payment + " р");
            }
        }
    }

    // 5-8. Принять заказ: взять то, что есть, назначить сборщика и курьера.
    // Возвращает false, если товара нет совсем или нет свободных людей
    boolean accept(Order order) {
        long now = clock.getNow();
        List<OrderItem> items = stock.availablePart(order.getRequested());
        if (items.isEmpty()) {
            return false;
        }
        PickingTask picking = findPicker(items, now);
        if (picking == null) {
            return false;
        }
        CourierTrip trip = findCourier(order.getUser().getLocation(), picking.end());
        if (trip == null) {
            return false;
        }
        order.accept(items, picking, trip);     // сначала заказ: он проверит, что его ещё можно принять
        items.forEach(stock::take);
        picking.picker().book(picking.start(), picking.end());
        trip.courier().book(trip.pickupAt(), trip.returnedAt());
        System.out.println(name + ": принят заказ " + order + " " + items + ", "
                + picking.picker() + ", " + trip.courier());
        return true;
    }

    // Сборщик, который раньше всех закончит сборку
    private PickingTask findPicker(List<OrderItem> items, long now) {
        PickingTask best = null;
        for (Picker picker : pickers) {
            long start = Math.max(now, picker.getBusyUntil());
            long end = start + picker.pickingTime(items);
            if (picker.canWork(start, end) && (best == null || end < best.end())) {
                best = new PickingTask(picker, start, end);
            }
        }
        return best;
    }

    // Курьер, который раньше всех доставит заказ и успеет вернуться до конца смены
    private CourierTrip findCourier(Point destination, long readyAt) {
        CourierTrip best = null;
        for (Courier courier : couriers) {
            long pickup = Math.max(readyAt, courier.getBusyUntil());
            long delivered = pickup + courier.deliveryTime(location, destination);
            long returned = delivered + courier.returnTime(location, destination);
            if (courier.canWork(pickup, returned) && (best == null || delivered < best.deliveredAt())) {
                best = new CourierTrip(courier, pickup, delivered, returned);
            }
        }
        return best;
    }

    public int stockOf(Product product) {
        return stock.quantityOf(product);
    }

    public Map<Product, Integer> getStock() {return stock.snapshot();}

    public List<Picker> getPickers() {return List.copyOf(pickers);}

    public List<Courier> getCouriers() {return List.copyOf(couriers);}

    @Override
    public String toString() {return name;}
}
