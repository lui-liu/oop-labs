# Лабораторная работа №2. Фабричный метод

**Вариант 13:** Фабричный метод. Вагон поезда.

Лабораторная показывает структуру порождающего паттерна **«Фабричный метод»** (Factory Method) на примере вагоностроительных заводов, которые выпускают разные типы вагонов.

## Задание

Реализовать несколько классов, которые демонстрируют структуру порождающего паттерна вокруг заданного класса. Каждый класс должен содержать:

- не менее 3 собственных атрибутов;
- не менее 3 собственных методов (геттеры и сеттеры обязательны и в это число не входят).

## Идея паттерна

Фабричный метод определяет общий интерфейс для создания объектов в базовом классе, но позволяет подклассам решать, объект какого именно класса создать.

В этом проекте абстрактный завод `CarriageWorks` умеет выпускать вагоны методом `produceCar()`, но не знает, какой именно вагон получится. Решение принимает подкласс, который переопределяет фабричный метод `createCar()`:

- `PassengerCarWorks` создаёт пассажирские вагоны (`PassengerCar`);
- `FreightCarWorks` создаёт грузовые вагоны (`FreightCar`).

## Структура

| Роль в паттерне | Класс | Описание |
|---|---|---|
| Продукт | `TrainCar` | Абстрактный вагон: номер, масса тары, сцепка |
| Конкретный продукт | `PassengerCar` | Пассажирский вагон: класс, места, пассажиры |
| Конкретный продукт | `FreightCar` | Грузовой вагон: тип груза, грузоподъёмность, загрузка |
| Создатель | `CarriageWorks` | Абстрактный завод с фабричным методом `createCar()` |
| Конкретный создатель | `PassengerCarWorks` | Завод пассажирских вагонов |
| Конкретный создатель | `FreightCarWorks` | Завод грузовых вагонов |
| Клиент | `Main` | Демонстрация работы всех классов |

### Диаграмма классов

```mermaid
classDiagram
    class TrainCar {
        <<abstract>>
        -String number
        -double emptyWeight
        -boolean coupled
        +getTypeName()* String
        +getTotalWeight()* double
        +describe()
        +couple()
        +uncouple()
    }
    class PassengerCar {
        -String carClass
        -int seatCount
        -int passengers
        +boardPassengers(int count) int
        +disembarkPassengers(int count) int
        +countFreeSeats() int
    }
    class FreightCar {
        -String cargoType
        -double maxLoad
        -double currentLoad
        +load(double tons) double
        +unload() double
        +calculateLoadPercent() double
    }
    class CarriageWorks {
        <<abstract>>
        -String name
        -int plan
        -int producedCount
        #createCar(String number)* TrainCar
        +produceCar(String number) TrainCar
        +calculateRemainingPlan() int
        +describe()
    }
    class PassengerCarWorks {
        -String carClass
        -int seatsPerCar
        -double carEmptyWeight
        #createCar(String number) TrainCar
        +retool(String carClass, int seatsPerCar)
        +calculateSeats(int cars) int
        +carsNeededFor(int passengers) int
    }
    class FreightCarWorks {
        -String cargoType
        -double maxLoad
        -double carEmptyWeight
        #createCar(String number) TrainCar
        +retool(String cargoType, double maxLoad)
        +calculateTotalLoad(int cars) double
        +carsNeededFor(double tons) int
    }

    TrainCar <|-- PassengerCar
    TrainCar <|-- FreightCar
    CarriageWorks <|-- PassengerCarWorks
    CarriageWorks <|-- FreightCarWorks
    CarriageWorks ..> TrainCar : создаёт
    PassengerCarWorks ..> PassengerCar : создаёт
    FreightCarWorks ..> FreightCar : создаёт
```

## Как это работает

```java
CarriageWorks works = new PassengerCarWorks("Тверской ВСЗ", 10, "купе", 36, 58.0);
TrainCar car = works.produceCar("001");   // внутри вызывается createCar()
car.describe();
```

Метод `produceCar()` написан один раз в базовом классе: он вызывает фабричный метод `createCar()`, увеличивает счётчик выпуска и возвращает вагон. Клиентский код работает с абстракциями `CarriageWorks` и `TrainCar` и не зависит от конкретных классов вагонов.

Чтобы добавить новый тип вагона, достаточно создать два класса: наследника `TrainCar` и наследника `CarriageWorks` с переопределённым `createCar()`. Существующий код при этом не меняется.

## Принципы SOLID

- **Единственная ответственность.** Вагон отвечает за своё состояние (пассажиры, груз, сцепка), завод отвечает за выпуск вагонов.
- **Открытость/закрытость.** Новые типы вагонов добавляются новыми классами, а существующие классы при этом не меняются.
- **Подстановка Лисков.** Любой наследник `CarriageWorks` можно использовать там, где ожидается завод, а любой наследник `TrainCar` — там, где ожидается вагон.
- **Разделение интерфейсов.** В `TrainCar` есть только то, что есть у любого вагона, а специфичные методы находятся в конкретных классах.
- **Инверсия зависимостей.** Метод `produceCar()` зависит от абстракции `TrainCar`, а не от конкретных вагонов.

## Структура проекта

```
Lab2/
├── TrainCar.java            # абстрактный продукт
├── PassengerCar.java        # конкретный продукт
├── FreightCar.java          # конкретный продукт
├── CarriageWorks.java       # абстрактный создатель
├── PassengerCarWorks.java   # конкретный создатель
├── FreightCarWorks.java     # конкретный создатель
└── Main.java                # демонстрация
```

## Запуск

Нужна Java 11 или новее.

```bash
javac -encoding UTF-8 *.java
java Main
```

## Пример вывода

```
=== Фабричный метод ===
Тверской ВСЗ: выпущен вагон №001
Уралвагонзавод: выпущен вагон №002
Вагон №001 [пассажирский], масса тары: 58.0 т, полная масса: 58.0 т, отцеплен
Класс: купе, пассажиры: 0/36

Вагон №002 [грузовой], масса тары: 24.0 т, полная масса: 24.0 т, отцеплен
Груз: уголь, загрузка: 0.0/69.0 т (0%)
```
