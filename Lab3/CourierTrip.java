package delivery;

// Поездка курьера: забрал -> доставил -> вернулся. Инвариант: моменты идут по порядку
public record CourierTrip(Courier courier, long pickupAt, long deliveredAt, long returnedAt) {

    public CourierTrip {
        if (courier == null) {
            throw new IllegalArgumentException("У доставки должен быть курьер");
        }
        if (pickupAt > deliveredAt || deliveredAt > returnedAt) {
            throw new IllegalArgumentException("Моменты доставки должны идти по порядку");
        }
    }
}
