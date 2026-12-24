import java.util.ArrayList;
import java.util.UUID;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
public class MainApp extends Application {
    private Store store;
    private ListView<String> shortListView;
    private TextArea detailsArea;
    private Label statusLabel;
    public void start(Stage stage) {
        store = new Store("Магазин одягу");
        ClothesStorage storage = new ClothesStorage();
        ArrayList<Clothes> loaded = storage.loadFromFile("input.txt");
        for (int i = 0; i < loaded.size(); i++) {
            store.addNewClothes(loaded.get(i), 1);
        }
        ComboBox<String> typeBox = new ComboBox<String>();
        typeBox.getItems().addAll("Pants", "Shirts", "Jeans", "PoloShirt");
        typeBox.setValue("Pants");
        TextField nameField = new TextField();
        nameField.setPromptText("Назва");
        ComboBox<Size> sizeBox = new ComboBox<Size>();
        sizeBox.getItems().addAll(Size.values());
        sizeBox.setValue(Size.M);
        TextField priceField = new TextField();
        priceField.setPromptText("Ціна");
        TextField colorField = new TextField();
        colorField.setPromptText("Колір");
        TextField extra1Field = new TextField();
        extra1Field.setPromptText("Крій / рукав");
        TextField extra2Field = new TextField();
        extra2Field.setPromptText("Wash / комір (для Jeans/Polo)");
        Button addButton = new Button("Додати");
        statusLabel = new Label();
        addButton.setOnAction(e -> {
            try {
                String name = nameField.getText().trim();
                Size size = sizeBox.getValue();
                double price = Double.parseDouble(priceField.getText().trim());
                String color = colorField.getText().trim();
                String extra1 = extra1Field.getText().trim();
                String extra2 = extra2Field.getText().trim();
                String type = typeBox.getValue();

                Clothes item;
                if ("Pants".equals(type)) {
                    item = new Pants(name, size, price, color, extra1);
                } else if ("Shirts".equals(type)) {
                    item = new Shirts(name, size, price, color, extra1);
                } else if ("Jeans".equals(type)) {
                    item = new Jeans(name, size, price, color, extra1, extra2);
                } else {
                    item = new PoloShirt(name, size, price, color, extra1, extra2);
                }
                store.addNewClothes(item, 1);
                refreshShortList();
                statusLabel.setText("Додано. UUID: " + item.getUuid());
            } catch (Exception ex) {
                statusLabel.setText("Помилка додавання: " + ex.getMessage());
            }
        });
        HBox addRow1 = new HBox(8, typeBox, nameField, sizeBox, priceField, colorField);
        HBox addRow2 = new HBox(8, extra1Field, extra2Field, addButton);
        shortListView = new ListView<String>();
        shortListView.setPrefHeight(180);
        TextField uuidSearchField = new TextField();
        uuidSearchField.setPromptText("Введіть UUID для пошуку");
        uuidSearchField.setPrefWidth(320);
        Button findButton = new Button("Знайти");
        detailsArea = new TextArea();
        detailsArea.setEditable(false);
        detailsArea.setPrefHeight(110);
        findButton.setOnAction(e -> {
            String raw = uuidSearchField.getText().trim();
            if (raw.isEmpty()) {
                detailsArea.setText("Помилка: введіть UUID.");
                return;
            }
            try {
                UUID targetUuid = UUID.fromString(raw);
                Clothes found = store.findByUuid(targetUuid);
                if (found == null) {
                    detailsArea.setText("Об'єкт з таким UUID не знайдено.");
                } else {
                    detailsArea.setText(found.getDetails() + "\n" + found.toString());
                }
            } catch (IllegalArgumentException ex) {
                detailsArea.setText("Помилка: некоректний формат UUID.");
            }
        });
        HBox searchRow = new HBox(8, uuidSearchField, findButton);
        VBox root = new VBox(
                10,
                new Label("Додавання об'єкта"),
                addRow1,
                addRow2,
                statusLabel,
                new Label("Колекція (коротко)"),
                shortListView,
                new Label("Пошук за UUID"),
                searchRow,
                new Label("Повна інформація"),
                detailsArea
        );
        root.setPadding(new Insets(12));
        refreshShortList();
        stage.setTitle("Lab 16 — UUID + JavaFX GUI");
        stage.setScene(new Scene(root, 780, 520));
        stage.show();
    }
    private void refreshShortList() {
        shortListView.getItems().clear();
        int count = store.getTotalItemsCount();
        for (int i = 0; i < count; i++) {
            Clothes item = store.getClothesAt(i);
            shortListView.getItems().add(item.getShortSummary());
        }
    }
    public static void main(String[] args) {
        launch(args);
    }
}