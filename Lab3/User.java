package delivery;

public final class User {
    private final String name;
    private final Point location;

    // Пользователь появляется только через регистрацию в сервисе
    User(String name, Point location) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя пользователя не может быть пустым");
        }
        if (location == null) {
            throw new IllegalArgumentException(name + ": нужно указать адрес");
        }
        this.name = name;
        this.location = location;
    }

    public Order makeOrder() {
        return new Order(this);
    }

    public Point getLocation() {return location;}

    @Override
    public String toString() {return name;}
}
