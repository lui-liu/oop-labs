package delivery;

// Сборка заказа: кто и когда. Инвариант: начало не позже конца
public record PickingTask(Picker picker, long start, long end) {

    public PickingTask {
        if (picker == null) {
            throw new IllegalArgumentException("У сборки должен быть сборщик");
        }
        if (start > end) {
            throw new IllegalArgumentException("Сборка не может закончиться раньше, чем началась");
        }
    }
}
