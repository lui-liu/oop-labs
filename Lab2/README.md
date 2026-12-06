# Лабораторная №2 — Фабричный метод. Вагон поезда (вариант 13)

## Роли классов в паттерне

| Роль в паттерне | Класс | Что делает |
|---|---|---|
| Продукт (Product) | `TrainCar` (абстрактный) | Общий тип всех вагонов: номер, масса тары, сцепка |
| Конкретные продукты | `PassengerCar`, `FreightCar` | Пассажирский и грузовой вагоны |
| Создатель (Creator) | `CarriageWorks` (абстрактный) | Вагоностроительный завод. Содержит **фабричный метод** `createCar()` и метод выпуска `produceCar()` |
| Конкретные создатели | `PassengerCarWorks`, `FreightCarWorks` | Переопределяют `createCar()` и возвращают свой тип вагона |
| Клиент | `Main` | Работает с заводами через `CarriageWorks`, а с вагонами через `TrainCar` |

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
    TrainCar <|-- PassengerCar
    TrainCar <|-- FreightCar
    CarriageWorks <|-- PassengerCarWorks
    CarriageWorks <|-- FreightCarWorks
    CarriageWorks ..> TrainCar : создаёт
    PassengerCarWorks ..> PassengerCar : создаёт
    FreightCarWorks ..> FreightCar : создаёт
```

## Наполнение классов

| Класс | Атрибуты | Собственные методы (без геттеров и сеттеров) |
|---|---|---|
| `TrainCar` | number, emptyWeight, coupled | describe, couple, uncouple |
| `PassengerCar` | carClass, seatCount, passengers | boardPassengers, disembarkPassengers, countFreeSeats |
| `FreightCar` | cargoType, maxLoad, currentLoad | load, unload, calculateLoadPercent |
| `CarriageWorks` | name, plan, producedCount | produceCar, calculateRemainingPlan, describe (+ фабричный метод createCar) |
| `PassengerCarWorks` | carClass, seatsPerCar, carEmptyWeight | retool, calculateSeats, carsNeededFor |
| `FreightCarWorks` | cargoType, maxLoad, carEmptyWeight | retool, calculateTotalLoad, carsNeededFor |

## Как работает фабричный метод

`CarriageWorks.produceCar(number)` — общий для всех заводов метод: он **вызывает `createCar(number)`**, увеличивает счётчик выпуска и возвращает вагон. Какой именно вагон получится, решает подкласс: `PassengerCarWorks` вернёт `PassengerCar`, `FreightCarWorks` вернёт `FreightCar`. Базовый класс о конкретных вагонах ничего не знает.

## SOLID

- **S (единственная ответственность):** вагон отвечает за своё состояние (пассажиры, груз), завод — за выпуск вагонов.
- **O (открытость/закрытость):** чтобы добавить, например, вагон-ресторан, достаточно создать `DiningCar extends TrainCar` и `DiningCarWorks extends CarriageWorks`. Существующие классы не меняются.
- **L (подстановка Барбары Лисков):** любой наследник `CarriageWorks` можно использовать там, где ожидается завод (цикл по `allWorks` в `Main`), и любой наследник `TrainCar` — там, где ожидается вагон.
- **I (разделение интерфейсов):** в `TrainCar` только то, что есть у любого вагона. Специфичные методы (`load`, `boardPassengers`) лежат в конкретных классах.
- **D (инверсия зависимостей):** `CarriageWorks.produceCar()` зависит от абстракции `TrainCar`, а не от конкретных вагонов.

## Возможные вопросы на защите

**Зачем фабричный метод, если можно написать `new PassengerCar(...)`?**
Тогда код выпуска был бы жёстко привязан к конкретным классам. С фабричным методом общий код (`produceCar`) написан один раз, а тип вагона меняется подменой подкласса-создателя.

**Где здесь сам фабричный метод?**
`protected abstract TrainCar createCar(String number)` в `CarriageWorks` и его переопределения в двух заводах.

**Почему `createCar` объявлен как `protected`?**
Снаружи вагоны получают через `produceCar()`, иначе выпуск не попадёт в счётчик завода. `createCar` — внутренняя точка расширения для подклассов.

**Почему продукт — абстрактный класс, а не интерфейс?**
У всех вагонов есть общее состояние (номер, масса тары, сцепка) и общая логика (`couple`, `uncouple`, `describe`). Интерфейс не может хранить поля, а по условию у каждого класса должны быть атрибуты.

**Чем фабричный метод отличается от абстрактной фабрики?**
Фабричный метод — это **один метод**, который создаёт **один продукт** и переопределяется в подклассах (наследование). Абстрактная фабрика — **объект с несколькими методами**, который создаёт **семейство** связанных продуктов (композиция).

**Зачем в `Main` приведения типов `(PassengerCar)`?**
`produceCar()` возвращает абстракцию `TrainCar` — так и задумано в паттерне. Приведение нужно только в демонстрации, чтобы вызвать специфичные методы конкретных вагонов.

**Как добавить новый тип вагона?**
Создать новый класс-продукт (наследник `TrainCar`) и новый завод (наследник `CarriageWorks`) с переопределённым `createCar`. Старый код не трогаем — это и есть принцип O.

## Запуск

```
javac -encoding UTF-8 *.java
java Main
```
