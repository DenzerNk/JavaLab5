public class Pants extends Clothes {
    private String fit;
    public Pants(String name, Size size, double price, String color, String fit) {
        super(name, size, price, color);
        setFit(fit);
    }
    public String getFit() {
        return fit;
    }
    public void setFit(String fit) {
        if (fit == null || fit.trim().isEmpty()) {
            throw new IllegalArgumentException("Фасон штанів не може бути порожнім.");
        }
        this.fit = fit;
    }
    public String toString() {
        return "Pants [uuid=" + getUuid() + ", name=" + getName() + ", size=" + getSize() + ", price=" + getPrice()
                + ", color=" + getColor() + ", fit=" + fit + "]";
    }
    public String getDetails() {
        return "Штани [" + getName() + "]: фасон " + fit + ", розмір " + getSize() + ", ціна " + getPrice()
                + " | UUID: " + getUuid();
    }
}