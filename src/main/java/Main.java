import java.util.ArrayList;
import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Clothes> wardrobe = new ArrayList<>();
        boolean running = true;
        while (running) {
            System.out.println("\nМеню");
            System.out.println("1 Створити базовий об'єкт одягу (Clothes)");
            System.out.println("2 Створити штани (Pants)");
            System.out.println("3 Створити сорочку/футболку (Shirts)");
            System.out.println("4 Вивести інформацію про всі об'єкти (поліморфізм)");
            System.out.println("5 Створити копію останнього об'єкта");
            System.out.println("6 Завершити роботу");
            System.out.print("Оберіть дію: ");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    try {
                        System.out.print("Назва: ");
                        String name = scanner.nextLine();
                        System.out.print("Розмір (S, M, L, XL, XXL): ");
                        Size size = Size.valueOf(scanner.nextLine().trim().toUpperCase());
                        System.out.print("Ціна: ");
                        double price = Double.parseDouble(scanner.nextLine());
                        System.out.print("Колір: ");
                        String color = scanner.nextLine();
                        Clothes newClothes = new Clothes(name, size, price, color);
                        wardrobe.add(newClothes);
                        System.out.println("Об'єкт Clothes успішно створено та додано");
                    } catch (NumberFormatException e) {
                        System.out.println("Ціна повинна бути числовим значенням");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Помилка валідації (можливо, невірний розмір): " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Невідома помилка: " + e.getMessage());
                    }
                    break;
                case "2":
                    try {
                        System.out.print("Назва штанів: ");
                        String name = scanner.nextLine();
                        System.out.print("Розмір (S, M, L, XL, XXL): ");
                        Size size = Size.valueOf(scanner.nextLine().trim().toUpperCase());
                        System.out.print("Ціна: ");
                        double price = Double.parseDouble(scanner.nextLine());
                        System.out.print("Колір: ");
                        String color = scanner.nextLine();
                        System.out.print("Фасон/крій (наприклад, Slim, Regular, Cargo): ");
                        String fit = scanner.nextLine();
                        Clothes pants = new Pants(name, size, price, color, fit);
                        wardrobe.add(pants);
                        System.out.println("Об'єкт Pants успішно створено та додано");
                    } catch (NumberFormatException e) {
                        System.out.println("Ціна повинна бути числовим значенням");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Помилка валідації: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Невідома помилка: " + e.getMessage());
                    }
                    break;
                case "3":
                    try {
                        System.out.print("Назва: ");
                        String name = scanner.nextLine();
                        System.out.print("Розмір (S, M, L, XL, XXL): ");
                        Size size = Size.valueOf(scanner.nextLine().trim().toUpperCase());
                        System.out.print("Ціна: ");
                        double price = Double.parseDouble(scanner.nextLine());
                        System.out.print("Колір: ");
                        String color = scanner.nextLine();
                        System.out.print("Тип рукава (наприклад, Короткий, Довгий): ");
                        String sleeveType = scanner.nextLine();
                        Clothes shirt = new Shirts(name, size, price, color, sleeveType);
                        wardrobe.add(shirt);
                        System.out.println("Об'єкт Shirts успішно створено та додано");
                    } catch (NumberFormatException e) {
                        System.out.println("Ціна повинна бути числовим значенням");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Помилка валідації: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Невідома помилка: " + e.getMessage());
                    }
                    break;
                case "4":
                    if (wardrobe.isEmpty()) {
                        System.out.println("Спочатку додайте об'єкти");
                    } else {
                        System.out.println("\nУсі об'єкти з колекції ArrayList<Clothes>:");
                        for (Clothes item : wardrobe) {
                            System.out.println(item.toString());
                        }
                    }
                    break;
                case "5":
                    if (wardrobe.isEmpty()) {
                        System.out.println("Немає об'єктів для копіювання. Спочатку створіть хоча б один");
                    } else {
                        try {
                            Clothes lastItem = wardrobe.get(wardrobe.size() - 1);
                            Clothes copiedItem = new Clothes(lastItem);
                            wardrobe.add(copiedItem);
                            System.out.println("Копію базових даних останнього об'єкта успішно створено!");
                        } catch (Exception e) {
                            System.out.println("Помилка при копіюванні: " + e.getMessage());
                        }
                    }
                    break;
                case "6":
                    running = false;
                    System.out.println("Роботу завершено");
                    break;
                default:
                    System.out.println("Некоректний вибір");
                    break;
            }
        }
        scanner.close();
    }
}