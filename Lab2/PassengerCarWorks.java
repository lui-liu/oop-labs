public class PassengerCarWorks extends CarriageWorks {
    private String carClass;
    private int seatsPerCar;
    private double carEmptyWeight;

    public PassengerCarWorks(String name, int plan,
                             String carClass, int seatsPerCar, double carEmptyWeight) {
        super(name, plan);
        setCarClass(carClass);
        setSeatsPerCar(seatsPerCar);
        setCarEmptyWeight(carEmptyWeight);
    }

    @Override
    protected TrainCar createCar(String number) {
        return new PassengerCar(number, carEmptyWeight, carClass, seatsPerCar);
    }

    @Override
    public void describe() {
        super.describe();
        System.out.println("Линия: пассажирские вагоны, класс: " + carClass
                + ", мест: " + seatsPerCar
                + ", масса тары: " + carEmptyWeight + " т");
    }

    public void retool(String carClass, int seatsPerCar) {
        if (seatsPerCar <= 0) {
            throw new IllegalArgumentException(getName() + ": число мест должно быть больше нуля");
        }
        setCarClass(carClass);
        setSeatsPerCar(seatsPerCar);
        System.out.println(getName() + ": линия переналажена на класс «" + carClass
                + "», мест в вагоне: " + seatsPerCar);
    }

    public int calculateSeats(int cars) {
        if (cars < 0) {
            throw new IllegalArgumentException(getName() + ": число вагонов не может быть отрицательным");
        }
        return cars * seatsPerCar;
    }

    public int carsNeededFor(int passengers) {
        if (passengers < 0) {
            throw new IllegalArgumentException(getName() + ": число пассажиров не может быть отрицательным");
        }
        return (int) Math.ceil((double) passengers / seatsPerCar);
    }

    public String getCarClass() { return carClass; }

    public int getSeatsPerCar() { return seatsPerCar; }

    public double getCarEmptyWeight() { return carEmptyWeight; }

    public void setCarClass(String carClass) {
        if (carClass == null || carClass.isBlank()) {
            throw new IllegalArgumentException(getName() + ": класс вагона не может быть пустым");
        }
        this.carClass = carClass;
    }

    public void setSeatsPerCar(int seatsPerCar) {
        if (seatsPerCar <= 0) {
            throw new IllegalArgumentException(getName() + ": число мест должно быть больше нуля");
        }
        this.seatsPerCar = seatsPerCar;
    }

    public void setCarEmptyWeight(double carEmptyWeight) {
        if (carEmptyWeight <= 0) {
            throw new IllegalArgumentException(getName() + ": масса тары должна быть больше нуля");
        }
        this.carEmptyWeight = carEmptyWeight;
    }
}
