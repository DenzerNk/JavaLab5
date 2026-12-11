import java.util.ArrayList;
import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ClothesStorage storage = new ClothesStorage();
        ArrayList<Clothes> items = storage.loadFromFile("input.txt");
        boolean running = true;
        while (running) {
            System.out.println("\nГоловне меню");
            System.out.println("1 Створити новий об'єкт");
            System.out.println("2 Вивести інформацію про всі об'єкти");
            System.out.println("3 Завершити роботу програми");
            System.out.print("Оберіть дію: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    createObjectMenu(scanner, items);
                    break;
                case "2":
                    if (items.isEmpty()) {
                        System.out.println("Колекція порожня. Спочатку створіть хоча б один об'єкт.");
                    } else {
                        System.out.println("\nУсі об'єкти з колекції ArrayList<Clothes>:");
                        for (Clothes item : items) {
                            System.out.println(item.getDetails());
                        }
                    }
                    break;
                case "3":
                    storage.saveToFile("input.txt", items);
                    System.out.println("Дані збережено у файл input.txt.");
                    running = false;
                    System.out.println("Роботу програми завершено.");
                    break;

                default:
                    System.out.println("Некоректний вибір. Оберіть 1, 2 або 3.");
                    break;
            }
        }
        scanner.close();
    }
    private static void createObjectMenu(Scanner scanner, ArrayList<Clothes> items) {
        System.out.println("\nОберіть тип об'єкта для створення:");
        System.out.println("1 Clothes (базовий об'єкт одягу)");
        System.out.println("2 Pants (штани)");
        System.out.println("3 Shirts (сорочка / футболка)");
        System.out.println("4 Jeans (джинси, нащадок Pants)");
        System.out.println("5 PoloShirt (поло, нащадок Shirts)");
        System.out.println("0 Повернутися до головного меню без створення об'єкта");
        System.out.print("Ваш вибір: ");
        String typeChoice = scanner.nextLine().trim();
        if ("0".equals(typeChoice)) {
            System.out.println("Повернення до головного меню. Об'єкт не створено.");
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
            Clothes createdItem;
            switch (typeChoice) {
                case "1":
                    createdItem = new Clothes(name, size, price, color);
                    break;
                case "2":
                    System.out.print("Фасон/крій (наприклад, Slim, Regular, Cargo): ");
                    String fit = scanner.nextLine();
                    createdItem = new Pants(name, size, price, color, fit);
                    break;
                case "3":
                    System.out.print("Тип рукава (наприклад, Короткий, Довгий): ");
                    String sleeveType = scanner.nextLine();
                    createdItem = new Shirts(name, size, price, color, sleeveType);
                    break;
                case "4":
                    System.out.print("Фасон/крій (наприклад, Slim, Regular): ");
                    String jeansFit = scanner.nextLine();
                    System.out.print("Стиль обробки (наприклад, Classic, Ripped, Dark Wash): ");
                    String washStyle = scanner.nextLine();
                    createdItem = new Jeans(name, size, price, color, jeansFit, washStyle);
                    break;
                case "5":
                    System.out.print("Тип рукава (наприклад, Короткий, Довгий): ");
                    String poloSleeve = scanner.nextLine();
                    System.out.print("Тип коміра (наприклад, Класичний комір, На ґудзиках): ");
                    String collarStyle = scanner.nextLine();
                    createdItem = new PoloShirt(name, size, price, color, poloSleeve, collarStyle);
                    break;
                default:
                    System.out.println("Невірний тип об'єкта. Повернення до головного меню.");
                    return;
            }
            items.add(createdItem);
            System.out.println("Об'єкт успішно створено та додано до колекції.");
        } catch (NumberFormatException e) {
            System.out.println("Помилка: ціна повинна бути числовим значенням.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Невідома помилка: " + e.getMessage());
        }
    }
}