public class PoloShirt extends Shirts {
    private String collarStyle;
    public PoloShirt(String name, Size size, double price, String color, String sleeveType, String collarStyle) {
        super(name, size, price, color, sleeveType);
        setCollarStyle(collarStyle);
    }
    public String getCollarStyle() {
        return collarStyle;
    }
    public void setCollarStyle(String collarStyle) {
        if (collarStyle == null || collarStyle.trim().isEmpty()) {
            throw new IllegalArgumentException("Тип коміра поло не може бути порожнім.");
        }
        this.collarStyle = collarStyle;
    }
    public String getStyleNote() {
        return "Поло з коміром типу: " + collarStyle;
    }
    public String toString() {
        return "PoloShirt [uuid=" + getUuid() + ", name=" + getName() + ", size=" + getSize() + ", price=" + getPrice()
                + ", color=" + getColor() + ", sleeveType=" + getSleeveType()
                + ", collarStyle=" + collarStyle + "]";
    }
    public String getDetails() {
        return "Поло [" + getName() + "]: рукав " + getSleeveType() + ", комір " + collarStyle
                + ", розмір " + getSize() + ", ціна " + getPrice() + " | UUID: " + getUuid();
    }
}