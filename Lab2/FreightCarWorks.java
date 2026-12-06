public class FreightCarWorks extends CarriageWorks {
    private String cargoType;
    private double maxLoad;
    private double carEmptyWeight;

    public FreightCarWorks(String name, int plan,
                           String cargoType, double maxLoad, double carEmptyWeight) {
        super(name, plan);
        setCargoType(cargoType);
        setMaxLoad(maxLoad);
        setCarEmptyWeight(carEmptyWeight);
    }

    @Override
    protected TrainCar createCar(String number) {
        return new FreightCar(number, carEmptyWeight, cargoType, maxLoad);
    }

    @Override
    public void describe() {
        super.describe();
        System.out.println("Линия: грузовые вагоны, груз: " + cargoType
                + ", грузоподъёмность: " + maxLoad + " т"
                + ", масса тары: " + carEmptyWeight + " т");
    }

    public void retool(String cargoType, double maxLoad) {
        if (maxLoad <= 0) {
            throw new IllegalArgumentException(getName() + ": грузоподъёмность должна быть больше нуля");
        }
        setCargoType(cargoType);
        setMaxLoad(maxLoad);
        System.out.println(getName() + ": линия переналажена под груз «" + cargoType
                + "», грузоподъёмность " + maxLoad + " т");
    }

    public double calculateTotalLoad(int cars) {
        if (cars < 0) {
            throw new IllegalArgumentException(getName() + ": число вагонов не может быть отрицательным");
        }
        return cars * maxLoad;
    }

    public int carsNeededFor(double tons) {
        if (tons < 0) {
            throw new IllegalArgumentException(getName() + ": масса груза не может быть отрицательной");
        }
        return (int) Math.ceil(tons / maxLoad);
    }

    public String getCargoType() { return cargoType; }

    public double getMaxLoad() { return maxLoad; }

    public double getCarEmptyWeight() { return carEmptyWeight; }

    public void setCargoType(String cargoType) {
        if (cargoType == null || cargoType.isBlank()) {
            throw new IllegalArgumentException(getName() + ": тип груза не может быть пустым");
        }
        this.cargoType = cargoType;
    }

    public void setMaxLoad(double maxLoad) {
        if (maxLoad <= 0) {
            throw new IllegalArgumentException(getName() + ": грузоподъёмность должна быть больше нуля");
        }
        this.maxLoad = maxLoad;
    }

    public void setCarEmptyWeight(double carEmptyWeight) {
        if (carEmptyWeight <= 0) {
            throw new IllegalArgumentException(getName() + ": масса тары должна быть больше нуля");
        }
        this.carEmptyWeight = carEmptyWeight;
    }
}
