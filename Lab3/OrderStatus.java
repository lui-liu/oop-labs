package delivery;

public enum OrderStatus {
    CREATED("создан"),
    ACCEPTED("принят складом"),
    PICKING("собирается"),
    READY("ждёт курьера"),
    DELIVERING("в пути"),
    DELIVERED("доставлен"),
    REJECTED("отклонён");

    private final String title;

    OrderStatus(String title) {
        this.title = title;
    }

    @Override
    public String toString() {return title;}
}
