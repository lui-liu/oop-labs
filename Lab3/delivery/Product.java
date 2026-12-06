package delivery;

public final class Product {
    private final int id;
    private final String name;

    public Product(int id, String name) {
        if (id <= 0) {
            throw new IllegalArgumentException("id товара должен быть больше нуля");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название товара не может быть пустым");
        }
        this.id = id;
        this.name = name;
    }

    // Товары с одинаковым id — один и тот же товар (нужно для Map в Stock и Order)
    @Override
    public boolean equals(Object other) {
        return other instanceof Product product && id == product.id;
    }

    @Override
    public int hashCode() {return Integer.hashCode(id);}

    @Override
    public String toString() {return name;}
}
