public class Main {
    public static void main(String[] args) {

        System.out.println("=== Создание заводов ===");
        PassengerCarWorks passengerWorks = new PassengerCarWorks("Тверской ВСЗ", 10,
                "купе", 36, 58.0);
        FreightCarWorks freightWorks = new FreightCarWorks("Уралвагонзавод", 20,
                "уголь", 69.0, 24.0);
        passengerWorks.describe();
        freightWorks.describe();

        System.out.println("\n=== Фабричный метод ===");
        CarriageWorks[] allWorks = {passengerWorks, freightWorks};
        TrainCar[] cars = new TrainCar[allWorks.length];
        for (int i = 0; i < allWorks.length; i++) {
            cars[i] = allWorks[i].produceCar("00" + (i + 1));   // клиент не знает, какой вагон создаётся
        }
        for (TrainCar car : cars) {
            car.describe();         // у каждого вагона своя версия describe()
            System.out.println();
        }

        System.out.println("=== Методы TrainCar ===");
        TrainCar firstCar = cars[0];
        firstCar.couple();
        firstCar.couple();          // уже прицеплен
        firstCar.uncouple();

        System.out.println("\n=== Методы PassengerCar ===");
        PassengerCar coupe = (PassengerCar) cars[0];
        int notBoarded = coupe.boardPassengers(40);
        System.out.println("Не хватило мест: " + notBoarded);
        System.out.println("Вышло пассажиров: " + coupe.disembarkPassengers(6));
        System.out.println("Свободных мест: " + coupe.countFreeSeats());

        System.out.println("\n=== Методы FreightCar ===");
        FreightCar coalCar = (FreightCar) cars[1];
        double notLoaded = coalCar.load(75);
        System.out.println("Не поместилось груза: " + notLoaded + " т");
        System.out.println("Загрузка: " + Math.round(coalCar.calculateLoadPercent()) + "%");
        System.out.println("Выгружено: " + coalCar.unload() + " т");

        System.out.println("\n=== Методы CarriageWorks ===");
        passengerWorks.produceCar("003");
        System.out.println("Осталось по плану: " + passengerWorks.calculateRemainingPlan());
        passengerWorks.describe();

        System.out.println("\n=== Методы PassengerCarWorks ===");
        System.out.println("Мест в 4 вагонах: " + passengerWorks.calculateSeats(4));
        System.out.println("Вагонов для 100 пассажиров: " + passengerWorks.carsNeededFor(100));
        passengerWorks.retool("плацкарт", 54);
        passengerWorks.produceCar("004").describe();

        System.out.println("\n=== Методы FreightCarWorks ===");
        System.out.println("Груза в 10 вагонах: " + freightWorks.calculateTotalLoad(10) + " т");
        System.out.println("Вагонов для 500 т: " + freightWorks.carsNeededFor(500));
        freightWorks.retool("зерно", 70.0);
        freightWorks.produceCar("005").describe();

        System.out.println("\n=== Геттеры и сеттеры ===");
        coalCar.setCargoType("щебень");
        coupe.setSeatCount(30);     // пассажиров станет не больше 30
        freightWorks.setPlan(25);
        System.out.println("Груз: " + coalCar.getCargoType()
                + ", пассажиров: " + coupe.getPassengers()
                + ", план: " + freightWorks.getPlan());

        System.out.println("\n=== Проверка некорректных данных ===");
        try {
            new FreightCarWorks("Тестовый завод", 5, "уголь", -10, 24.0);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        try {
            passengerWorks.retool("СВ", 0);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        try {
            coalCar.setCurrentLoad(100);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
