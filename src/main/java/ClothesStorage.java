import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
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
        if ("CLOTHES".equals(type)) {
            if (parts.length != 5) {
                throw new IllegalArgumentException("очікується 5 полів для CLOTHES");
            }
            return new Clothes(name, size, price, color);
        } else if ("PANTS".equals(type)) {
            if (parts.length != 6) {
                throw new IllegalArgumentException("очікується 6 полів для PANTS");
            }
            String fit = parts[5].trim();
            return new Pants(name, size, price, color, fit);
        } else if ("SHIRTS".equals(type)) {
            if (parts.length != 6) {
                throw new IllegalArgumentException("очікується 6 полів для SHIRTS");
            }
            String sleeveType = parts[5].trim();
            return new Shirts(name, size, price, color, sleeveType);
        } else if ("JEANS".equals(type)) {
            if (parts.length != 7) {
                throw new IllegalArgumentException("очікується 7 полів для JEANS");
            }
            String fit = parts[5].trim();
            String washStyle = parts[6].trim();
            return new Jeans(name, size, price, color, fit, washStyle);
        } else if ("POLOSHIRT".equals(type)) {
            if (parts.length != 7) {
                throw new IllegalArgumentException("очікується 7 полів для POLOSHIRT");
            }
            String sleeveType = parts[5].trim();
            String collarStyle = parts[6].trim();
            return new PoloShirt(name, size, price, color, sleeveType, collarStyle);
        } else {
            throw new IllegalArgumentException("невідомий тип об'єкта: " + type);
        }
    }
    private String formatItem(Clothes item) {
        if (item instanceof Jeans) {
            Jeans jeans = (Jeans) item;
            return "JEANS" + SEP + jeans.getName() + SEP + jeans.getSize() + SEP
                    + jeans.getPrice() + SEP + jeans.getColor() + SEP
                    + jeans.getFit() + SEP + jeans.getWashStyle();
        } else if (item instanceof PoloShirt) {
            PoloShirt polo = (PoloShirt) item;
            return "POLOSHIRT" + SEP + polo.getName() + SEP + polo.getSize() + SEP
                    + polo.getPrice() + SEP + polo.getColor() + SEP
                    + polo.getSleeveType() + SEP + polo.getCollarStyle();
        } else if (item instanceof Pants) {
            Pants pants = (Pants) item;
            return "PANTS" + SEP + pants.getName() + SEP + pants.getSize() + SEP
                    + pants.getPrice() + SEP + pants.getColor() + SEP + pants.getFit();
        } else if (item instanceof Shirts) {
            Shirts shirts = (Shirts) item;
            return "SHIRTS" + SEP + shirts.getName() + SEP + shirts.getSize() + SEP
                    + shirts.getPrice() + SEP + shirts.getColor() + SEP + shirts.getSleeveType();
        } else {
            return "CLOTHES" + SEP + item.getName() + SEP + item.getSize() + SEP
                    + item.getPrice() + SEP + item.getColor();
        }
    }
}