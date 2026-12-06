package delivery;

import java.util.List;

public final class Picker extends Worker {
    private static final long PICK_TIME = 45;   // секунд на один id товара

    public Picker(String name) {
        super(name);
    }

    @Override
    public String getRole() {return "сборщик";}

    long pickingTime(List<OrderItem> items) {
        return items.size() * PICK_TIME;
    }
}
