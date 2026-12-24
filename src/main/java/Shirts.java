public class Shirts extends Clothes {
    private String sleeveType;
    public Shirts(String name, Size size, double price, String color, String sleeveType) {
        super(name, size, price, color);
        setSleeveType(sleeveType);
    }
    public String getSleeveType() {
        return sleeveType;
    }
    public void setSleeveType(String sleeveType) {
        if (sleeveType == null || sleeveType.trim().isEmpty()) {
            throw new IllegalArgumentException("Тип рукава не може бути порожнім.");
        }
        this.sleeveType = sleeveType;
    }
    public String toString() {
        return "Shirts [uuid=" + getUuid() + ", name=" + getName() + ", size=" + getSize() + ", price=" + getPrice()
                + ", color=" + getColor() + ", sleeveType=" + sleeveType + "]";
    }
    public String getDetails() {
        return "Сорочка/футболка [" + getName() + "]: рукав " + sleeveType + ", розмір " + getSize() + ", ціна " + getPrice()
                + " | UUID: " + getUuid();
    }
}