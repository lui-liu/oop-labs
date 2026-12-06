public abstract class CarriageWorks {
    private String name;
    private int plan;
    private int producedCount;

    public CarriageWorks(String name, int plan) {
        setName(name);
        setPlan(plan);
        producedCount = 0;
    }

    // Фабричный метод: подклассы решают, какой именно вагон создать
    protected abstract TrainCar createCar(String number);

    public TrainCar produceCar(String number) {
        TrainCar car = createCar(number);
        producedCount++;
        System.out.println(name + ": выпущен вагон №" + car.getNumber());
        return car;
    }

    public int calculateRemainingPlan() {
        return Math.max(0, plan - producedCount);
    }

    public void describe() {
        System.out.println("Завод: " + name
                + ", выпущено: " + producedCount + " из " + plan + " по плану");
    }

    public String getName() { return name; }

    public int getPlan() { return plan; }

    public int getProducedCount() { return producedCount; }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название завода не может быть пустым");
        }
        this.name = name;
    }

    public void setPlan(int plan) {
        if (plan <= 0) {
            throw new IllegalArgumentException(name + ": план должен быть больше нуля");
        }
        this.plan = plan;
    }

    public void setProducedCount(int producedCount) {
        if (producedCount < 0) {
            throw new IllegalArgumentException(name + ": число вагонов не может быть отрицательным");
        }
        this.producedCount = producedCount;
    }
}
