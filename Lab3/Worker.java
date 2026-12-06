package delivery;

// Работник склада. Инварианты: одна смена за раз, смена от 1 до 12 часов,
// работу можно дать только внутри смены и только когда работник свободен.
// Смену открывает, закрывает и даёт работу только склад (методы package-private).
public abstract class Worker {
    public static final int HOURLY_RATE = 300;
    public static final int MAX_SHIFT_HOURS = 12;

    private final String name;
    private int balance;
    private boolean onShift;
    private int shiftHours;
    private long shiftEnd;
    private long busyUntil;

    // Конструктор package-private: наследники только Picker и Courier
    Worker(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя работника не может быть пустым");
        }
        this.name = name;
    }

    public abstract String getRole();

    void startShift(long now, int hours) {
        if (onShift) {
            throw new IllegalStateException(name + ": смена ещё не закончилась");
        }
        if (hours <= 0 || hours > MAX_SHIFT_HOURS) {
            throw new IllegalArgumentException(name + ": смена должна быть от 1 до " + MAX_SHIFT_HOURS + " часов");
        }
        onShift = true;
        shiftHours = hours;
        shiftEnd = now + hours * Clock.HOUR;
        busyUntil = now;
    }

    // Закрыть смену и получить оплату
    int finishShift(long now) {
        if (!onShift) {
            throw new IllegalStateException(name + ": сейчас нет смены");
        }
        if (now < shiftEnd) {
            throw new IllegalStateException(name + ": смена ещё идёт до " + Clock.format(shiftEnd));
        }
        int payment = shiftHours * HOURLY_RATE;
        balance += payment;
        onShift = false;
        return payment;
    }

    boolean canWork(long start, long end) {
        return onShift && start <= end && busyUntil <= start && end <= shiftEnd;
    }

    // Занять работника на отрезок [start, end]
    void book(long start, long end) {
        if (!canWork(start, end)) {
            throw new IllegalStateException(name + ": не может работать с " + Clock.format(start)
                    + " до " + Clock.format(end));
        }
        busyUntil = end;
    }

    public String getName() {return name;}

    public int getBalance() {return balance;}

    public long getShiftEnd() {return shiftEnd;}

    public long getBusyUntil() {return busyUntil;}

    @Override
    public String toString() {return getRole() + " " + name;}
}
