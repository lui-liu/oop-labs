public abstract class TrainCar {
    private String number;
    private double emptyWeight;
    private boolean coupled;

    public TrainCar(String number, double emptyWeight) {
        setNumber(number);
        setEmptyWeight(emptyWeight);
        coupled = false;
    }

    public abstract String getTypeName();

    public abstract double getTotalWeight();

    public void describe() {
        System.out.println("Вагон №" + number + " [" + getTypeName() + "]"
                + ", масса тары: " + emptyWeight + " т"
                + ", полная масса: " + getTotalWeight() + " т"
                + ", " + (coupled ? "прицеплен" : "отцеплен"));
    }

    public void couple() {
        if (coupled) {
            System.out.println("Вагон №" + number + " уже прицеплен");
            return;
        }
        coupled = true;
        System.out.println("Вагон №" + number + " прицеплен");
    }

    public void uncouple() {
        if (!coupled) {
            System.out.println("Вагон №" + number + " уже отцеплен");
            return;
        }
        coupled = false;
        System.out.println("Вагон №" + number + " отцеплен");
    }

    public String getNumber() { return number; }

    public double getEmptyWeight() { return emptyWeight; }

    public boolean isCoupled() { return coupled; }

    public void setNumber(String number) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Номер вагона не может быть пустым");
        }
        this.number = number;
    }

    public void setEmptyWeight(double emptyWeight) {
        if (emptyWeight <= 0) {
            throw new IllegalArgumentException("Масса тары должна быть больше нуля");
        }
        this.emptyWeight = emptyWeight;
    }

    public void setCoupled(boolean coupled) {
        this.coupled = coupled;
    }
}
