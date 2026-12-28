import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.UUID;
public class Store {
    private String name;
    private ArrayList<Clothes> clothesList;
    private ArrayList<Integer> quantities;
    public Store(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва магазину не може бути порожньою");
        }
        this.name = name.trim();
        this.clothesList = new ArrayList<Clothes>();
        this.quantities = new ArrayList<Integer>();
    }
    public String getName() {
        return name;
    }
    public void addNewClothes(Clothes cl, int quantity) {
        if (cl == null) {
            throw new IllegalArgumentException("Об'єкт одягу не може бути null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Кількість товару повинна бути більшою за 0");
        }
        int existingIndex = findMatchingIndex(cl);
        if (existingIndex >= 0) {
            Integer currentQty = quantities.get(existingIndex);
            quantities.set(existingIndex, Integer.valueOf(currentQty.intValue() + quantity));
        } else {
            clothesList.add(cl);
            quantities.add(Integer.valueOf(quantity));
        }
    }
    public boolean update(Clothes existingObject, Clothes newObject) {
        if (existingObject == null || newObject == null || clothesList.isEmpty()) {
            return false;
        }
        UUID targetUuid = existingObject.getUuid();
        if (targetUuid == null) {
            return false;
        }
        for (int i = 0; i < clothesList.size(); i++) {
            Clothes current = clothesList.get(i);
            if (targetUuid.equals(current.getUuid())) {
                restoreUuid(newObject, current.getUuid());
                clothesList.set(i, newObject);
                return true;
            }
        }
        return false;
    }
    public boolean delete(Clothes existingObject) {
        if (existingObject == null || clothesList.isEmpty()) {
            return false;
        }
        UUID targetUuid = existingObject.getUuid();
        if (targetUuid == null) {
            return false;
        }
        for (int i = 0; i < clothesList.size(); i++) {
            if (targetUuid.equals(clothesList.get(i).getUuid())) {
                clothesList.remove(i);
                quantities.remove(i);
                return true;
            }
        }
        return false;
    }
    private void restoreUuid(Clothes target, UUID uuid) {
        if (uuid == null) {
            return;
        }
        try {
            Field field = Clothes.class.getDeclaredField("uuid");
            field.setAccessible(true);
            field.set(target, uuid);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Не вдалося зберегти UUID при оновленні: " + e.getMessage(), e);
        }
    }
    private int findMatchingIndex(Clothes target) {
        for (int i = 0; i < clothesList.size(); i++) {
            Clothes existing = clothesList.get(i);
            if (existing.equals(target) || isSameProduct(existing, target)) {
                return i;
            }
        }
        return -1;
    }
    private boolean isSameProduct(Clothes a, Clothes b) {
        return a.getClass().equals(b.getClass())
                && a.getName().equalsIgnoreCase(b.getName())
                && a.getColor().equalsIgnoreCase(b.getColor())
                && a.getSize() == b.getSize()
                && Double.compare(a.getPrice(), b.getPrice()) == 0;
    }
    public ArrayList<Clothes> searchByName(String nameQuery) {
        ArrayList<Clothes> result = new ArrayList<Clothes>();
        if (nameQuery == null || nameQuery.trim().isEmpty()) {
            return result;
        }
        String normalized = nameQuery.trim().toLowerCase();
        for (int i = 0; i < clothesList.size(); i++) {
            Clothes item = clothesList.get(i);
            if (item.getName().toLowerCase().contains(normalized)) {
                result.add(item);
            }
        }
        return result;
    }
    public ArrayList<Clothes> searchByColor(String colorQuery) {
        ArrayList<Clothes> result = new ArrayList<Clothes>();
        if (colorQuery == null || colorQuery.trim().isEmpty()) {
            return result;
        }
        String normalized = colorQuery.trim().toLowerCase();
        for (int i = 0; i < clothesList.size(); i++) {
            Clothes item = clothesList.get(i);
            if (item.getColor().toLowerCase().contains(normalized)) {
                result.add(item);
            }
        }
        return result;
    }
    public ArrayList<Clothes> searchBySize(Size targetSize) {
        ArrayList<Clothes> result = new ArrayList<Clothes>();
        if (targetSize == null) {
            return result;
        }
        for (int i = 0; i < clothesList.size(); i++) {
            Clothes item = clothesList.get(i);
            if (item.getSize() == targetSize) {
                result.add(item);
            }
        }
        return result;
    }
    public Clothes findByUuid(UUID targetUuid) {
        if (targetUuid == null) {
            return null;
        }
        for (int i = 0; i < clothesList.size(); i++) {
            Clothes item = clothesList.get(i);
            if (targetUuid.equals(item.getUuid())) {
                return item;
            }
        }
        return null;
    }
    public void printAllWithQuantities() {
        if (clothesList.isEmpty()) {
            System.out.println("У магазині \"" + name + "\" немає товарів");
            return;
        }
        System.out.println("\nАсортимент магазину \"" + name + "\":");
        for (int i = 0; i < clothesList.size(); i++) {
            Clothes item = clothesList.get(i);
            Integer qty = quantities.get(i);
            System.out.println((i + 1) + ". " + item.getDetails() + " | Кількість: " + qty);
        }
    }
    public void printSearchResults(ArrayList<Clothes> matches, String criterion) {
        if (matches.isEmpty()) {
            System.out.println("Жоден об'єкт не відповідає умовам пошуку (" + criterion + ")");
            return;
        }
        System.out.println("\nЗнайдені об'єкти (" + criterion + "):");
        for (int i = 0; i < matches.size(); i++) {
            Clothes item = matches.get(i);
            int idx = clothesList.indexOf(item);
            String qtyInfo = idx >= 0 ? " | Кількість: " + quantities.get(idx) : "";
            System.out.println(item.getDetails() + qtyInfo);
        }
    }
    public int getTotalItemsCount() {
        return clothesList.size();
    }
    public Clothes getClothesAt(int index) {
        return clothesList.get(index);
    }
    public int getQuantityAt(int index) {
        return quantities.get(index).intValue();
    }
}