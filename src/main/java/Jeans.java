public class Jeans extends Pants {
    private String washStyle;
    public Jeans(String name, Size size, double price, String color, String fit, String washStyle) {
        super(name, size, price, color, fit);
        setWashStyle(washStyle);
    }
    public String getWashStyle() {
        return washStyle;
    }
    public void setWashStyle(String washStyle) {
        if (washStyle == null || washStyle.trim().isEmpty()) {
            throw new IllegalArgumentException("Стиль обробки джинсів не може бути порожнім.");
        }
        this.washStyle = washStyle;
    }
    public String getCareHint() {
        return "Прати виворітною стороною у холодній воді (" + washStyle + ")";
    }
    public String toString() {
        return "Jeans [uuid=" + getUuid() + ", name=" + getName() + ", size=" + getSize() + ", price=" + getPrice()
                + ", color=" + getColor() + ", fit=" + getFit() + ", washStyle=" + washStyle + "]";
    }
    public String getDetails() {
        return "Джинси [" + getName() + "]: фасон " + getFit() + ", обробка " + washStyle
                + ", розмір " + getSize() + ", ціна " + getPrice() + " | UUID: " + getUuid();
    }
}