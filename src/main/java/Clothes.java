import java.util.Objects;
import java.util.UUID;
public abstract class Clothes implements Comparable<Clothes>, Identifiable {
    private final UUID uuid;
    private String name;
    private Size size;
    private double price;
    private String color;
    public Clothes(String name, Size size, double price, String color) {
        this.uuid = UUID.randomUUID();
        setName(name);
        setSize(size);
        setPrice(price);
        setColor(color);
    }
    public Clothes(Clothes other) {
        if (other == null) {
            throw new IllegalArgumentException("Об'єкт для копіювання не може бути null");
        }
        this.uuid = other.uuid;
        this.name = other.name;
        this.size = other.size;
        this.price = other.price;
        this.color = other.color;
    }
    public UUID getUuid() {
        return uuid;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва не може бути порожньою.");
        }
        this.name = name;
    }
    public Size getSize() {
        return size;
    }
    public void setSize(Size size) {
        if (size == null) {
            throw new IllegalArgumentException("Розмір не може бути порожнім.");
        }
        this.size = size;
    }
    public double getPrice() {
        return price;
    }
    public void setPrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Ціна повинна бути більшою за нуль");
        }
        this.price = price;
    }
    public String getColor() {
        return color;
    }
    public void setColor(String color) {
        if (color == null || color.trim().isEmpty()) {
            throw new IllegalArgumentException("Колір не може бути порожнім");
        }
        this.color = color;
    }
    public int compareTo(Clothes other) {
        if (other == null) {
            throw new NullPointerException("Неможливо порівняти об'єкт з null");
        }
        int byName = this.name.compareToIgnoreCase(other.name);
        if (byName != 0) {
            return byName;
        }
        int byPrice = Double.compare(this.price, other.price);
        if (byPrice != 0) {
            return byPrice;
        }
        int bySize = this.size.compareTo(other.size);
        if (bySize != 0) {
            return bySize;
        }
        int byColor = this.color.compareToIgnoreCase(other.color);
        if (byColor != 0) {
            return byColor;
        }
        return this.getClass().getName().compareTo(other.getClass().getName());
    }
    public String getShortSummary() {
        return getClass().getSimpleName() + ": " + name + " | UUID: " + uuid;
    }
    public String toString() {
        return "Clothes [uuid=" + uuid + ", name=" + name + ", size=" + size + ", price=" + price + ", color=" + color + "]";
    }
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Clothes clothes = (Clothes) obj;
        if (Double.compare(clothes.price, price) != 0) return false;
        if (!name.equalsIgnoreCase(clothes.name)) return false;
        if (size != clothes.size) return false;
        return color.equalsIgnoreCase(clothes.color);
    }
    public int hashCode() {
        return Objects.hash(name.toLowerCase(), size, price, color.toLowerCase(), getClass());
    }
    public String getDetails() {
        return "Базовий одяг: " + name + " (" + size + ", " + color + ", " + price + ") | UUID: " + uuid;
    }
}