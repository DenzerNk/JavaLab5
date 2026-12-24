import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;
import java.util.UUID;
public class Main {
    public static void main(String[] args) {
        String configPath = "db.properties";
        if (args != null && args.length > 0 && args[0] != null && !args[0].trim().isEmpty()) {
            configPath = args[0].trim();
        }
        DatabaseManager dbManager = initDatabaseManager(configPath);
        Scanner scanner = new Scanner(System.in);
        ClothesStorage storage = new ClothesStorage();
        Store store = new Store("Магазин одягу");
        ArrayList<Clothes> initialItems = storage.loadFromFile("input.txt");
        populateStoreFromList(store, initialItems);
        boolean running = true;
        while (running) {
            System.out.println("\nГоловне меню (" + store.getName() + ")");
            System.out.println("1 Пошук об'єкта");
            System.out.println("2 Створити новий об'єкт");
            System.out.println("3 Модифікувати об'єкт");
            System.out.println("4 Видалити об'єкт");
            System.out.println("5 Вивести інформацію про всі об'єкти та їх кількість");
            System.out.println("6 Вивести відсортовану інформацію про всі об'єкти");
            System.out.println("7 Завершити роботу програми");
            System.out.print("Оберіть дію: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    searchMenu(scanner, store);
                    break;
                case "2":
                    createObjectMenu(scanner, store, dbManager);
                    break;
                case "3":
                    updateObjectMenu(scanner, store);
                    break;
                case "4":
                    deleteObjectMenu(scanner, store);
                    break;
                case "5":
                    store.printAllWithQuantities();
                    break;
                case "6":
                    printSortedClothes(scanner, store);
                    break;
                case "7":
                    ArrayList<Clothes> currentItems = collectStoreItems(store);
                    storage.saveToFile("input.txt", currentItems);
                    System.out.println("Дані збережено у файл input.txt");
                    running = false;
                    System.out.println("Роботу програми завершено");
                    break;
                default:
                    System.out.println("Некоректний вибір. Оберіть від 1 до 7");
                    break;
            }
        }
        scanner.close();
    }
    private static DatabaseManager initDatabaseManager(String configPath) {
        if (configPath == null || configPath.trim().isEmpty()) {
            System.out.println("Увага: шлях до конфігу БД не задано. Збереження у БД вимкнено.");
            return null;
        }
        try {
            System.out.println("Ініціалізація DatabaseManager з файлу: " + configPath.trim());
            return new DatabaseManager(configPath.trim());
        } catch (IOException e) {
            System.out.println("Помилка читання конфігурації БД: " + e.getMessage());
            return null;
        } catch (IllegalArgumentException e) {
            System.out.println("Некоректна конфігурація БД: " + e.getMessage());
            return null;
        }
    }
    private static void printSortedClothes(Scanner scanner, Store store) {
        int count = store.getTotalItemsCount();
        if (count == 0) {
            System.out.println("Колекція порожня. Немає об'єктів для сортування.");
            return;
        }
        System.out.println("\nОберіть критерій сортування:");
        System.out.println("1. Сортувати за ціною (від дешевого до дорогого)");
        System.out.println("2. Сортувати за назвою (А-Я, без регістру)");
        System.out.println("3. Сортувати за розміром (від меншого до більшого)");
        System.out.println("0. Повернутися в головне меню");
        System.out.print("Ваш вибір: ");
        String sortChoice = scanner.nextLine().trim();
        if ("0".equals(sortChoice)) {
            System.out.println("Повернення до головного меню без сортування.");
            return;
        }
        Comparator<Clothes> comparator = null;
        if ("1".equals(sortChoice)) {
            comparator = (o1, o2) -> {
                int byPrice = Double.compare(o1.getPrice(), o2.getPrice());
                if (byPrice != 0) {
                    return byPrice;
                }
                return o1.compareTo(o2);
            };
        } else if ("2".equals(sortChoice)) {
            comparator = (o1, o2) -> {
                int byName = o1.getName().compareToIgnoreCase(o2.getName());
                if (byName != 0) {
                    return byName;
                }
                return o1.compareTo(o2);
            };
        } else if ("3".equals(sortChoice)) {
            comparator = (o1, o2) -> {
                int bySize = o1.getSize().compareTo(o2.getSize());
                if (bySize != 0) {
                    return bySize;
                }
                return o1.compareTo(o2);
            };
        } else {
            System.out.println("Некоректний вибір критерію. Повернення до головного меню.");
            return;
        }
        ArrayList<Clothes> sortedItems = new ArrayList<Clothes>();
        for (int i = 0; i < count; i++) {
            sortedItems.add(store.getClothesAt(i));
        }
        Collections.sort(sortedItems, comparator);
        System.out.println("\nВідсортований список об'єктів:");
        for (int i = 0; i < sortedItems.size(); i++) {
            Clothes item = sortedItems.get(i);
            int quantity = 0;
            for (int j = 0; j < count; j++) {
                if (store.getClothesAt(j).equals(item)) {
                    quantity = store.getQuantityAt(j);
                    break;
                }
            }
            System.out.println((i + 1) + ". " + item.getDetails() + " | Кількість: " + quantity);
        }
    }
    private static void populateStoreFromList(Store store, ArrayList<Clothes> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            store.addNewClothes(items.get(i), 1);
        }
    }
    private static ArrayList<Clothes> collectStoreItems(Store store) {
        ArrayList<Clothes> result = new ArrayList<Clothes>();
        int count = store.getTotalItemsCount();
        for (int i = 0; i < count; i++) {
            Clothes item = store.getClothesAt(i);
            int qty = store.getQuantityAt(i);
            for (int q = 0; q < qty; q++) {
                result.add(item);
            }
        }
        return result;
    }
    private static void searchMenu(Scanner scanner, Store store) {
        if (store.getTotalItemsCount() == 0) {
            System.out.println("Колекція порожня. Пошук неможливий");
            return;
        }
        boolean searching = true;
        while (searching) {
            System.out.println("\nПідменю пошуку об'єктів:");
            System.out.println("1 Пошук за назвою");
            System.out.println("2 Пошук за кольором");
            System.out.println("3 Пошук за розміром (S, M, L, XL, XXL)");
            System.out.println("4 Пошук за максимальною ціною");
            System.out.println("5 Пошук за UUID");
            System.out.println("0 Повернутися до головного меню");
            System.out.print("Оберіть критерій пошуку: ");
            String searchChoice = scanner.nextLine().trim();
            switch (searchChoice) {
                case "1":
                    searchByName(scanner, store);
                    break;
                case "2":
                    searchByColor(scanner, store);
                    break;
                case "3":
                    searchBySize(scanner, store);
                    break;
                case "4":
                    searchByMaxPrice(scanner, store);
                    break;
                case "5":
                    searchByUuid(scanner, store);
                    break;
                case "0":
                    searching = false;
                    System.out.println("Повернення до головного меню");
                    break;
                default:
                    System.out.println("Оберіть пункт від 0 до 5");
                    break;
            }
        }
    }
    private static void searchByName(Scanner scanner, Store store) {
        System.out.print("Введіть назву або її частину: ");
        String query = scanner.nextLine().trim();
        if (query.isEmpty()) {
            System.out.println("Пошуковий запит не може бути порожнім");
            return;
        }
        ArrayList<Clothes> matches = store.searchByName(query);
        store.printSearchResults(matches, "за заданою назвою");
    }
    private static void searchByColor(Scanner scanner, Store store) {
        System.out.print("Введіть колір або його частину: ");
        String query = scanner.nextLine().trim();
        if (query.isEmpty()) {
            System.out.println("Колір не може бути порожнім");
            return;
        }
        ArrayList<Clothes> matches = store.searchByColor(query);
        store.printSearchResults(matches, "за заданим кольором");
    }
    private static void searchBySize(Scanner scanner, Store store) {
        System.out.print("Введіть розмір (S, M, L, XL, XXL): ");
        String sizeInput = scanner.nextLine().trim().toUpperCase();
        try {
            Size targetSize = Size.valueOf(sizeInput);
            ArrayList<Clothes> matches = store.searchBySize(targetSize);
            store.printSearchResults(matches, "за розміром " + targetSize);
        } catch (IllegalArgumentException e) {
            System.out.println("Некоректний розмір. Доступні значення: S, M, L, XL, XXL");
        }
    }
    private static void searchByMaxPrice(Scanner scanner, Store store) {
        System.out.print("Введіть максимальну ціну: ");
        String priceInput = scanner.nextLine().trim();
        try {
            double maxPrice = Double.parseDouble(priceInput);
            if (maxPrice < 0) {
                System.out.println("Ціна не може бути від'ємною");
                return;
            }
            ArrayList<Clothes> matches = new ArrayList<Clothes>();
            int count = store.getTotalItemsCount();
            for (int i = 0; i < count; i++) {
                Clothes item = store.getClothesAt(i);
                if (item.getPrice() <= maxPrice) {
                    matches.add(item);
                }
            }
            store.printSearchResults(matches, "з ціною не вище " + maxPrice);
        } catch (NumberFormatException e) {
            System.out.println("Помилка: введіть коректне числове значення ціни");
        }
    }
    private static void searchByUuid(Scanner scanner, Store store) {
        System.out.print("Введіть UUID: ");
        String rawUuid = scanner.nextLine().trim();
        if (rawUuid.isEmpty()) {
            System.out.println("UUID не може бути порожнім");
            return;
        }
        try {
            UUID targetUuid = UUID.fromString(rawUuid);
            Clothes found = store.findByUuid(targetUuid);
            if (found == null) {
                System.out.println("Об'єкт з UUID " + targetUuid + " не знайдено.");
                return;
            }
            ArrayList<Clothes> matches = new ArrayList<Clothes>();
            matches.add(found);
            store.printSearchResults(matches, "за UUID " + targetUuid);
        } catch (IllegalArgumentException e) {
            System.out.println("Некоректний формат UUID.");
        }
    }
    private static void createObjectMenu(Scanner scanner, Store store, DatabaseManager dbManager) {
        System.out.println("\nОберіть тип об'єкта для створення:");
        System.out.println("1 Pants (штани)");
        System.out.println("2 Shirts (сорочка / футболка)");
        System.out.println("3 Jeans (джинси, нащадок Pants)");
        System.out.println("4 PoloShirt (поло, нащадок Shirts)");
        System.out.println("0 Повернутися до головного меню без створення об'єкта");
        System.out.print("Ваш вибір: ");
        String typeChoice = scanner.nextLine().trim();
        if ("0".equals(typeChoice)) {
            System.out.println("Повернення до головного меню. Об'єкт не створено");
            return;
        }
        try {
            System.out.print("Назва: ");
            String name = scanner.nextLine();
            System.out.print("Розмір (S, M, L, XL, XXL): ");
            Size size = Size.valueOf(scanner.nextLine().trim().toUpperCase());
            System.out.print("Ціна: ");
            double price = Double.parseDouble(scanner.nextLine());
            System.out.print("Колір: ");
            String color = scanner.nextLine();
            System.out.print("Кількість: ");
            int quantity = Integer.parseInt(scanner.nextLine().trim());
            Clothes createdItem;
            switch (typeChoice) {
                case "1":
                    System.out.print("Фасон/крій (наприклад, Slim, Regular, Cargo): ");
                    String fit = scanner.nextLine();
                    createdItem = new Pants(name, size, price, color, fit);
                    break;
                case "2":
                    System.out.print("Тип рукава (наприклад, Короткий, Довгий): ");
                    String sleeveType = scanner.nextLine();
                    createdItem = new Shirts(name, size, price, color, sleeveType);
                    break;
                case "3":
                    System.out.print("Фасон/крій (наприклад, Slim, Regular): ");
                    String jeansFit = scanner.nextLine();
                    System.out.print("Стиль обробки (наприклад, Classic, Ripped, Dark Wash): ");
                    String washStyle = scanner.nextLine();
                    createdItem = new Jeans(name, size, price, color, jeansFit, washStyle);
                    break;
                case "4":
                    System.out.print("Тип рукава (наприклад, Короткий, Довгий): ");
                    String poloSleeve = scanner.nextLine();
                    System.out.print("Тип коміра (наприклад, Класичний комір, На ґудзиках): ");
                    String collarStyle = scanner.nextLine();
                    createdItem = new PoloShirt(name, size, price, color, poloSleeve, collarStyle);
                    break;
                default:
                    System.out.println("Невірний тип об'єкта. Повернення до головного меню");
                    return;
            }
            store.addNewClothes(createdItem, quantity);
            System.out.println("Об'єкт успішно оброблено в Store (додано або оновлено кількість)");
            if (dbManager != null) {
                System.out.println("Збереження об'єкта у базу даних...");
                dbManager.insertClothes(createdItem);
            } else {
                System.out.println("Увага: DatabaseManager не ініціалізовано, запис у БД пропущено.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Помилка: ціна або кількість повинні бути числовим значенням");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Невідома помилка: " + e.getMessage());
        }
    }
    private static void updateObjectMenu(Scanner scanner, Store store) {
        int count = store.getTotalItemsCount();
        if (count == 0) {
            System.out.println("Колекція порожня. Модифікація неможлива.");
            return;
        }
        store.printAllWithQuantities();
        System.out.print("Оберіть номер об'єкта для модифікації (1-" + count + "): ");
        int index;
        try {
            index = Integer.parseInt(scanner.nextLine().trim()) - 1;
        } catch (NumberFormatException e) {
            System.out.println("Некоректний номер об'єкта.");
            return;
        }
        if (index < 0 || index >= count) {
            System.out.println("Об'єкт з таким номером не знайдено.");
            return;
        }
        Clothes existing = store.getClothesAt(index);
        System.out.println("Оберіть атрибут для зміни:");
        System.out.println("1. Назва");
        System.out.println("2. Розмір");
        System.out.println("3. Ціна");
        System.out.println("4. Колір");
        System.out.print("Ваш вибір: ");
        String attrChoice = scanner.nextLine().trim();
        String newName = existing.getName();
        Size newSize = existing.getSize();
        double newPrice = existing.getPrice();
        String newColor = existing.getColor();
        try {
            if ("1".equals(attrChoice)) {
                System.out.print("Нова назва: ");
                newName = scanner.nextLine();
            } else if ("2".equals(attrChoice)) {
                System.out.print("Новий розмір (S, M, L, XL, XXL): ");
                newSize = Size.valueOf(scanner.nextLine().trim().toUpperCase());
            } else if ("3".equals(attrChoice)) {
                System.out.print("Нова ціна: ");
                newPrice = Double.parseDouble(scanner.nextLine().trim());
            } else if ("4".equals(attrChoice)) {
                System.out.print("Новий колір: ");
                newColor = scanner.nextLine();
            } else {
                System.out.println("Некоректний вибір атрибута.");
                return;
            }
            Clothes updated = rebuildClothesWithSameType(existing, newName, newSize, newPrice, newColor);
            boolean ok = store.update(existing, updated);
            if (ok) {
                System.out.println("Об'єкт успішно оновлено.");
            } else {
                System.out.println("Об'єкт не знайдено в колекції.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Помилка: ціна повинна бути числовим значенням.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }
    private static void deleteObjectMenu(Scanner scanner, Store store) {
        int count = store.getTotalItemsCount();
        if (count == 0) {
            System.out.println("Колекція порожня. Видалення неможливе.");
            return;
        }
        store.printAllWithQuantities();
        System.out.print("Оберіть номер об'єкта для видалення (1-" + count + "): ");
        int index;
        try {
            index = Integer.parseInt(scanner.nextLine().trim()) - 1;
        } catch (NumberFormatException e) {
            System.out.println("Некоректний номер об'єкта.");
            return;
        }
        if (index < 0 || index >= count) {
            System.out.println("Об'єкт з таким номером не знайдено.");
            return;
        }
        Clothes target = store.getClothesAt(index);
        System.out.print("Підтвердити видалення \"" + target.getName() + "\"? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (!"y".equals(confirm) && !"yes".equals(confirm)) {
            System.out.println("Видалення скасовано.");
            return;
        }
        boolean removed = store.delete(target);
        if (removed) {
            System.out.println("Об'єкт успішно видалено.");
        } else {
            System.out.println("Об'єкт не знайдено в колекції.");
        }
    }
    private static Clothes rebuildClothesWithSameType(
            Clothes source, String name, Size size, double price, String color) {
        Clothes result;
        if (source instanceof Jeans) {
            Jeans jeans = (Jeans) source;
            result = new Jeans(name, size, price, color, jeans.getFit(), jeans.getWashStyle());
        } else if (source instanceof Pants) {
            Pants pants = (Pants) source;
            result = new Pants(name, size, price, color, pants.getFit());
        } else if (source instanceof PoloShirt) {
            PoloShirt polo = (PoloShirt) source;
            result = new PoloShirt(name, size, price, color, polo.getSleeveType(), polo.getCollarStyle());
        } else if (source instanceof Shirts) {
            Shirts shirt = (Shirts) source;
            result = new Shirts(name, size, price, color, shirt.getSleeveType());
        } else {
            throw new IllegalArgumentException("Невідомий тип об'єкта.");
        }
        return result;
    }
}