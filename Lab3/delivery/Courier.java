package delivery;

public final class Courier extends Worker {
    private static final long LEAVE_TIME = Clock.MINUTE;     // выйти со склада
    private static final long HANDOVER_TIME = Clock.MINUTE;  // отдать заказ

    public Courier(String name) {
        super(name);
    }

    @Override
    public String getRole() {return "курьер";}

    long deliveryTime(Point warehouse, Point user) {
        return LEAVE_TIME + warehouse.walkTimeTo(user) + HANDOVER_TIME;
    }

    long returnTime(Point warehouse, Point user) {
        return warehouse.walkTimeTo(user);
    }
}
