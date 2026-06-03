package ua.lpnu.homeappliances.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import ua.lpnu.homeappliances.model.*;

import ua.lpnu.homeappliances.util.Generated;

/**
 * Dialog for adding or editing a home appliance.
 */
@Generated
public class ApplianceDialog extends Dialog<Appliance> {

    private ComboBox<String> typeCombo;
    private TextField nameField;
    private TextField brandField;
    private TextField powerField;
    private ComboBox<Room> roomCombo;
    private CheckBox pluggedInCheck;
    private TextField extra1Field;
    private TextField extra2Field;
    private ComboBox<String> extra1Combo;
    private Label extra1Label;
    private Label extra2Label;
    private Label errorLabel;
    private Appliance pendingResult;

    private static final String[] KITCHEN_FUNCTIONS = {
            "Холодильник", "Мікрохвильовка", "Чайник", "Посудомийна машина",
            "Духова шафа", "Тостер", "Мультиварка", "Пральна машина", "Витяжка"
    };
    private static final String[] CLIMATE_MODES = {"Опалення", "Охолодження", "Вентиляція"};
    private static final String[] ENTERTAINMENT_TYPES = {
            "Телевізор", "Ноутбук", "Комп'ютер", "Ігрова консоль", "Аудіосистема", "Проектор"
    };

    public ApplianceDialog(Appliance existing) {
        setTitle(existing == null ? "Додати прилад" : "Редагувати прилад: " + existing.getName());
        initModality(Modality.APPLICATION_MODAL);

        ButtonType saveBtn = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);
        getDialogPane().setPrefWidth(520);
        getDialogPane().setStyle("-fx-background-color: white;");

        getDialogPane().setContent(buildContent(existing));

        if (existing != null) {
            populateFields(existing);
        }
        typeCombo.valueProperty().addListener((obs, old, nw) -> updateExtraFields(nw));
        updateExtraFields(typeCombo.getValue());

        // Keep dialog open if validation fails
        Button saveBtnNode = (Button) getDialogPane().lookupButton(saveBtn);
        saveBtnNode.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            pendingResult = buildAppliance();
            if (pendingResult == null) {
                e.consume();
            }
        });

        setResultConverter(btn -> {
            if (btn == saveBtn) return pendingResult;
            return null;
        });
    }

    private VBox buildContent(Appliance existing) {
        String headerTxt = existing == null ? "Введіть дані нового приладу"
                : "Редагування: " + existing.getName();
        Label header = new Label(headerTxt);
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        header.setTextFill(Color.web("#1A237E"));
        header.setPadding(new Insets(0, 0, 10, 0));
        header.setStyle("-fx-border-color: transparent transparent #E3F2FD transparent; -fx-border-width: 0 0 2 0; -fx-padding: 0 0 10 0;");

        errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #c62828; -fx-font-size: 12px;");
        errorLabel.setVisible(false);

        typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Кухонний", "Кліматичний", "Розважальний", "Освітлення");
        typeCombo.setValue("Кухонний");

        nameField  = new TextField();
        brandField = new TextField();
        powerField = new TextField();

        roomCombo = new ComboBox<>();
        roomCombo.getItems().addAll(Room.values());
        roomCombo.setValue(Room.LIVING_ROOM);

        pluggedInCheck = new CheckBox("Підключено до розетки");

        extra1Label = new Label("Функція");
        extra1Combo = new ComboBox<>();
        extra1Field = new TextField();

        extra2Label = new Label("Режим");
        extra2Field = new TextField();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12, 0, 8, 0));

        addRow(grid, 0, "Тип приладу:", typeCombo);
        addRow(grid, 1, "Назва:", nameField);
        addRow(grid, 2, "Бренд:", brandField);
        addRow(grid, 3, "Потужність (Вт):", powerField);
        addRow(grid, 4, "Кімната:", roomCombo);
        addRow(grid, 5, "", pluggedInCheck);
        addRowLabel(grid, 6, extra1Label, extra1Combo);
        addRowLabel(grid, 7, extra2Label, extra2Field);

        return new VBox(8, header, errorLabel, grid);
    }

    private void addRow(GridPane g, int row, String label, javafx.scene.Node control) {
        if (!label.isEmpty()) {
            Label l = new Label(label);
            l.setMinWidth(150);
            g.add(l, 0, row);
        }
        GridPane.setHgrow(control, Priority.ALWAYS);
        if (control instanceof TextField tf) tf.setPrefWidth(280);
        if (control instanceof ComboBox<?> cb) cb.setPrefWidth(280);
        g.add(control, 1, row);
    }

    private void addRowLabel(GridPane g, int row, Label label, javafx.scene.Node control) {
        label.setMinWidth(150);
        g.add(label, 0, row);
        GridPane.setHgrow(control, Priority.ALWAYS);
        if (control instanceof ComboBox<?> cb) cb.setPrefWidth(280);
        g.add(control, 1, row);
    }

    private void updateExtraFields(String type) {
        if (type == null) return;
        extra1Combo.setVisible(false);
        extra1Field.setVisible(false);
        extra2Field.setVisible(false);
        extra2Label.setVisible(false);

        switch (type) {
            case "Кухонний" -> {
                extra1Label.setText("Функція:");
                extra1Combo.getItems().setAll(KITCHEN_FUNCTIONS);
                if (extra1Combo.getValue() == null || extra1Combo.getItems().isEmpty()) {
                    extra1Combo.setValue(KITCHEN_FUNCTIONS[0]);
                }
                extra1Combo.setVisible(true);
            }
            case "Кліматичний" -> {
                extra1Label.setText("Площа покриття (м²):");
                extra1Field.setPromptText("напр. 20.0");
                extra1Field.setVisible(true);
                extra2Label.setText("Режим:");
                extra2Label.setVisible(true);
                extra2Field.setPromptText(String.join(" / ", CLIMATE_MODES));
                extra2Field.setVisible(true);
            }
            case "Розважальний" -> {
                extra1Label.setText("Діагональ екрану (дюйм):");
                extra1Field.setPromptText("напр. 55.0  (0 якщо немає)");
                extra1Field.setVisible(true);
                extra2Label.setText("Вид пристрою:");
                extra2Label.setVisible(true);
                extra2Field.setPromptText(String.join(" / ", ENTERTAINMENT_TYPES));
                extra2Field.setVisible(true);
            }
            case "Освітлення" -> {
                extra1Label.setText("Яскравість (лм):");
                extra1Field.setPromptText("напр. 800");
                extra1Field.setVisible(true);
                extra2Label.setText("Колірна температура (K):");
                extra2Label.setVisible(true);
                extra2Field.setPromptText("напр. 4000");
                extra2Field.setVisible(true);
            }
        }
    }

    private void populateFields(Appliance a) {
        typeCombo.setValue(a.getApplianceType());
        nameField.setText(a.getName());
        brandField.setText(a.getBrand());
        powerField.setText(String.valueOf(a.getPowerWatts()));
        roomCombo.setValue(a.getRoom());
        pluggedInCheck.setSelected(a.isPluggedIn());

        if (a instanceof KitchenAppliance ka) {
            extra1Combo.setValue(ka.getFunction());
        } else if (a instanceof ClimateAppliance ca) {
            extra1Field.setText(String.valueOf(ca.getCoverageAreaM2()));
            extra2Field.setText(ca.getClimateMode());
        } else if (a instanceof EntertainmentAppliance ea) {
            extra1Field.setText(String.valueOf(ea.getScreenDiagonalInch()));
            extra2Field.setText(ea.getEntertainmentType());
        } else if (a instanceof LightingAppliance la) {
            extra1Field.setText(String.valueOf(la.getLumens()));
            extra2Field.setText(String.valueOf(la.getColorTemperatureK()));
        }
    }

    private Appliance buildAppliance() {
        errorLabel.setVisible(false);
        String name  = nameField.getText().trim();
        String brand = brandField.getText().trim();
        if (name.isEmpty() || brand.isEmpty()) {
            setError("Назва та бренд є обов'язковими полями.");
            return null;
        }
        double power;
        String powerText = powerField.getText().trim();
        if (powerText.isEmpty()) {
            setError("Поле потужності не може бути порожнім.");
            return null;
        }
        try {
            power = Double.parseDouble(powerText.replace(',', '.'));
            if (power <= 0) {
                setError("Потужність повинна бути більшою за 0 Вт.");
                return null;
            }
        } catch (NumberFormatException e) {
            setError("Помилка: введіть число (наприклад, 1500, 100.5 або 100,5).");
            return null;
        }

        Room room = roomCombo.getValue();
        boolean plugged = pluggedInCheck.isSelected();
        String type = typeCombo.getValue();

        return switch (type) {
            case "Кухонний" -> {
                String fn = extra1Combo.getValue() != null ? extra1Combo.getValue() : "";
                yield new KitchenAppliance(name, brand, power, room, plugged, fn);
            }
            case "Кліматичний" -> {
                double area = parseDoubleOrZero(extra1Field.getText());
                String mode = extra2Field.getText().trim();
                yield new ClimateAppliance(name, brand, power, room, plugged, area, mode);
            }
            case "Розважальний" -> {
                double diag = parseDoubleOrZero(extra1Field.getText());
                String et = extra2Field.getText().trim();
                yield new EntertainmentAppliance(name, brand, power, room, plugged, diag, et);
            }
            case "Освітлення" -> {
                int lumens   = parseIntOrZero(extra1Field.getText());
                int colorTemp = parseIntOrZero(extra2Field.getText());
                yield new LightingAppliance(name, brand, power, room, plugged, lumens, colorTemp);
            }
            default -> null;
        };
    }

    private void setError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private double parseDoubleOrZero(String s) {
        try { return Double.parseDouble(s.trim()); } catch (NumberFormatException e) { return 0; }
    }

    private int parseIntOrZero(String s) {
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return 0; }
    }
}
