package delivery;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Модельное время в секундах от начала первых суток
public final class Clock {
    public static final long MINUTE = 60;
    public static final long HOUR = 60 * MINUTE;
    public static final long DAY = 24 * HOUR;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private long now;

    public Clock(long start) {
        if (start < 0) {
            throw new IllegalArgumentException("Время не может быть отрицательным");
        }
        now = start;
    }

    // Время двигает только сервис доставки
    void advanceTo(long moment) {
        if (moment < now) {
            throw new IllegalArgumentException("Время нельзя повернуть назад: сейчас " + format(now));
        }
        now = moment;
    }

    public static long at(int day, int hours, int minutes) {
        if (day < 1 || hours < 0 || hours > 23 || minutes < 0 || minutes > 59) {
            throw new IllegalArgumentException("Некорректный момент времени");
        }
        return (day - 1) * DAY + hours * HOUR + minutes * MINUTE;
    }

    public static String format(long moment) {
        return "д" + (moment / DAY + 1) + " " + LocalTime.ofSecondOfDay(moment % DAY).format(FORMAT);
    }

    public long getNow() {return now;}
}
