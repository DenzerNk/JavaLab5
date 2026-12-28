import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.UUID;
public class ClothesStorage {
    private static final String DELIMITER = "\\|";
    private static final String SEP = "|";
    public ArrayList<Clothes> loadFromFile(String filePath) {
        ArrayList<Clothes> loadedItems = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Файл " + filePath + " не знайдено. Починаємо з порожньої колекції.");
            return loadedItems;
        }
        int lineNumber = 0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                try {
                    Clothes item = parseLine(trimmed);
                    loadedItems.add(item);
                } catch (IllegalArgumentException e) {
                    System.out.println("Попередження: пропущено некоректний рядок #" + lineNumber
                            + " (" + e.getMessage() + ")");
                }
            }
        } catch (IOException e) {
            System.out.println("Помилка читання файлу " + filePath + ": " + e.getMessage());
        }
        return loadedItems;
    }
    public void saveToFile(String filePath, ArrayList<Clothes> items) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            for (int i = 0; i < items.size(); i++) {
                Clothes item = items.get(i);
                writer.write(formatItem(item));
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Помилка запису у файл " + filePath + ": " + e.getMessage());
        }
    }
    private Clothes parseLine(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length < 5) {
            throw new IllegalArgumentException("недостатньо полів");
        }
        String type = parts[0].trim().toUpperCase();
        String name = parts[1].trim();
        Size size = Size.valueOf(parts[2].trim().toUpperCase());
        double price = Double.parseDouble(parts[3].trim());
        String color = parts[4].trim();
        Clothes item;
        UUID uuid = null;
        if ("PANTS".equals(type)) {
            if (parts.length != 6 && parts.length != 7) {
                throw new IllegalArgumentException("очікується 6 або 7 полів для PANTS");
            }
            String fit = parts[5].trim();
            item = new Pants(name, size, price, color, fit);
            if (parts.length == 7) {
                uuid = parseOptionalUuid(parts[6].trim());
            }
        } else if ("SHIRTS".equals(type)) {
            if (parts.length != 6 && parts.length != 7) {
                throw new IllegalArgumentException("очікується 6 або 7 полів для SHIRTS");
            }
            String sleeveType = parts[5].trim();
            item = new Shirts(name, size, price, color, sleeveType);
            if (parts.length == 7) {
                uuid = parseOptionalUuid(parts[6].trim());
            }
        } else if ("JEANS".equals(type)) {
            if (parts.length != 7 && parts.length != 8) {
                throw new IllegalArgumentException("очікується 7 або 8 полів для JEANS");
            }
            String fit = parts[5].trim();
            String washStyle = parts[6].trim();
            item = new Jeans(name, size, price, color, fit, washStyle);
            if (parts.length == 8) {
                uuid = parseOptionalUuid(parts[7].trim());
            }
        } else if ("POLOSHIRT".equals(type)) {
            if (parts.length != 7 && parts.length != 8) {
                throw new IllegalArgumentException("очікується 7 або 8 полів для POLOSHIRT");
            }
            String sleeveType = parts[5].trim();
            String collarStyle = parts[6].trim();
            item = new PoloShirt(name, size, price, color, sleeveType, collarStyle);
            if (parts.length == 8) {
                uuid = parseOptionalUuid(parts[7].trim());
            }
        } else {
            throw new IllegalArgumentException("непідтримуваний або невідомий тип об'єкта: " + type);
        }
        if (uuid != null) {
            restoreUuid(item, uuid);
        }
        return item;
    }
    private UUID parseOptionalUuid(String raw) {
        if (raw.isEmpty()) {
            return null;
        }
        return UUID.fromString(raw);
    }
    private void restoreUuid(Clothes item, UUID uuid) {
        try {
            Field field = Clothes.class.getDeclaredField("uuid");
            field.setAccessible(true);
            field.set(item, uuid);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Не вдалося відновити UUID: " + e.getMessage(), e);
        }
    }
    private String formatItem(Clothes item) {
        String base;
        if (item instanceof Jeans) {
            Jeans jeans = (Jeans) item;
            base = "JEANS" + SEP + jeans.getName() + SEP + jeans.getSize() + SEP
                    + jeans.getPrice() + SEP + jeans.getColor() + SEP
                    + jeans.getFit() + SEP + jeans.getWashStyle();
        } else if (item instanceof PoloShirt) {
            PoloShirt polo = (PoloShirt) item;
            base = "POLOSHIRT" + SEP + polo.getName() + SEP + polo.getSize() + SEP
                    + polo.getPrice() + SEP + polo.getColor() + SEP
                    + polo.getSleeveType() + SEP + polo.getCollarStyle();
        } else if (item instanceof Pants) {
            Pants pants = (Pants) item;
            base = "PANTS" + SEP + pants.getName() + SEP + pants.getSize() + SEP
                    + pants.getPrice() + SEP + pants.getColor() + SEP + pants.getFit();
        } else if (item instanceof Shirts) {
            Shirts shirts = (Shirts) item;
            base = "SHIRTS" + SEP + shirts.getName() + SEP + shirts.getSize() + SEP
                    + shirts.getPrice() + SEP + shirts.getColor() + SEP + shirts.getSleeveType();
        } else {
            throw new IllegalArgumentException("Невідомий підклас Clothes: " + item.getClass().getName());
        }
        return base + SEP + item.getUuid();
    }
}