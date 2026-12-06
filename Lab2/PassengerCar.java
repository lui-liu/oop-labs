public class PassengerCar extends TrainCar {
    private static final double PASSENGER_WEIGHT = 0.1;

    private String carClass;
    private int seatCount;
    private int passengers;

    public PassengerCar(String number, double emptyWeight, String carClass, int seatCount) {
        super(number, emptyWeight);
        setCarClass(carClass);
        setSeatCount(seatCount);
        passengers = 0;
    }

    @Override
    public String getTypeName() { return "пассажирский"; }

    @Override
    public double getTotalWeight() {
        return getEmptyWeight() + passengers * PASSENGER_WEIGHT;
    }

    @Override
    public void describe() {
        super.describe();
        System.out.println("Класс: " + carClass
                + ", пассажиры: " + passengers + "/" + seatCount);
    }

    public int boardPassengers(int count) {
        if (count < 0) {
            throw new IllegalArgumentException(getNumber() + ": число пассажиров не может быть отрицательным");
        }
        int boarded = Math.min(count, countFreeSeats());
        passengers += boarded;
        return count - boarded;
    }

    public int disembarkPassengers(int count) {
        if (count < 0) {
            throw new IllegalArgumentException(getNumber() + ": число пассажиров не может быть отрицательным");
        }
        int left = Math.min(count, passengers);
        passengers -= left;
        return left;
    }

    public int countFreeSeats() {
        return seatCount - passengers;
    }

    public String getCarClass() { return carClass; }

    public int getSeatCount() { return seatCount; }

    public int getPassengers() { return passengers; }

    public void setCarClass(String carClass) {
        if (carClass == null || carClass.isBlank()) {
            throw new IllegalArgumentException(getNumber() + ": класс вагона не может быть пустым");
        }
        this.carClass = carClass;
    }

    public void setSeatCount(int seatCount) {
        if (seatCount <= 0) {
            throw new IllegalArgumentException(getNumber() + ": число мест должно быть больше нуля");
        }
        this.seatCount = seatCount;
        passengers = Math.min(passengers, seatCount);
    }

    public void setPassengers(int passengers) {
        if (passengers < 0 || passengers > seatCount) {
            throw new IllegalArgumentException(getNumber() + ": некорректное число пассажиров (от 0 до " + seatCount + ")");
        }
        this.passengers = passengers;
    }
}
