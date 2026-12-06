public class FreightCar extends TrainCar {
    private String cargoType;
    private double maxLoad;
    private double currentLoad;

    public FreightCar(String number, double emptyWeight, String cargoType, double maxLoad) {
        super(number, emptyWeight);
        setCargoType(cargoType);
        setMaxLoad(maxLoad);
        currentLoad = 0;
    }

    @Override
    public String getTypeName() { return "грузовой"; }

    @Override
    public double getTotalWeight() {
        return getEmptyWeight() + currentLoad;
    }

    @Override
    public void describe() {
        super.describe();
        System.out.println("Груз: " + cargoType
                + ", загрузка: " + currentLoad + "/" + maxLoad + " т"
                + " (" + Math.round(calculateLoadPercent()) + "%)");
    }

    public double load(double tons) {
        if (tons < 0) {
            throw new IllegalArgumentException(getNumber() + ": масса груза не может быть отрицательной");
        }
        double loaded = Math.min(tons, maxLoad - currentLoad);
        currentLoad += loaded;
        return tons - loaded;
    }

    public double unload() {
        double removed = currentLoad;
        currentLoad = 0;
        return removed;
    }

    public double calculateLoadPercent() {
        return currentLoad / maxLoad * 100;
    }

    public String getCargoType() { return cargoType; }

    public double getMaxLoad() { return maxLoad; }

    public double getCurrentLoad() { return currentLoad; }

    public void setCargoType(String cargoType) {
        if (cargoType == null || cargoType.isBlank()) {
            throw new IllegalArgumentException(getNumber() + ": тип груза не может быть пустым");
        }
        this.cargoType = cargoType;
    }

    public void setMaxLoad(double maxLoad) {
        if (maxLoad <= 0) {
            throw new IllegalArgumentException(getNumber() + ": грузоподъёмность должна быть больше нуля");
        }
        this.maxLoad = maxLoad;
        currentLoad = Math.min(currentLoad, maxLoad);
    }

    public void setCurrentLoad(double currentLoad) {
        if (currentLoad < 0 || currentLoad > maxLoad) {
            throw new IllegalArgumentException(getNumber() + ": некорректная загрузка (от 0 до " + maxLoad + " т)");
        }
        this.currentLoad = currentLoad;
    }
}
