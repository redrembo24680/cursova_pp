package ua.lpnu.homeappliances.ui;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import ua.lpnu.homeappliances.model.Appliance;
import ua.lpnu.homeappliances.service.PowerAnalysisService;

import java.util.List;

import ua.lpnu.homeappliances.util.Generated;

/**
 * Dialog for searching appliances by power consumption range.
 */
@Generated
public class SearchDialog extends Dialog<Void> {

    public SearchDialog(PowerAnalysisService analysisService) {
        setTitle("🔍 Пошук за діапазоном потужності");
        initModality(Modality.APPLICATION_MODAL);
        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        getDialogPane().setPrefWidth(640);
        getDialogPane().setStyle("-fx-background-color: #f3f4f9;");

        Label header = new Label("Знайти прилади за діапазоном потужності (Вт)");
        header.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        TextField minField = new TextField("0");
        minField.setPrefWidth(100);
        TextField maxField = new TextField("5000");
        maxField.setPrefWidth(100);
        Label errorLbl = new Label();
        errorLbl.setStyle("-fx-text-fill: #c62828;");

        Button searchBtn = new Button("🔍 Шукати");
        searchBtn.setStyle("-fx-background-color: #1565c0; -fx-text-fill: white; -fx-background-radius: 5;");

        @SuppressWarnings("unchecked")
        TableView<Appliance> results = new TableView<>();
        results.setPrefHeight(320);
        results.setPlaceholder(new Label("Натисніть «Шукати» для відображення результатів."));

        TableColumn<Appliance, String> typeCol = new TableColumn<>("Тип");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getApplianceType()));
        typeCol.setPrefWidth(110);

        TableColumn<Appliance, String> nameCol = new TableColumn<>("Назва");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        nameCol.setPrefWidth(170);

        TableColumn<Appliance, String> brandCol = new TableColumn<>("Бренд");
        brandCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBrand()));
        brandCol.setPrefWidth(120);

        TableColumn<Appliance, Number> powerCol = new TableColumn<>("Потужність (Вт)");
        powerCol.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getPowerWatts()));
        powerCol.setPrefWidth(130);

        TableColumn<Appliance, String> roomCol = new TableColumn<>("Кімната");
        roomCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRoom().getDisplayName()));
        roomCol.setPrefWidth(110);

        //noinspection unchecked
        results.getColumns().addAll(typeCol, nameCol, brandCol, powerCol, roomCol);

        Label countLbl = new Label();

        searchBtn.setOnAction(e -> {
            errorLbl.setText("");
            double min, max;
            try {
                min = Double.parseDouble(minField.getText().trim());
                max = Double.parseDouble(maxField.getText().trim());
                if (min > max) throw new IllegalArgumentException();
            } catch (Exception ex) {
                errorLbl.setText("Введіть коректний діапазон (мін ≤ макс, числа > 0).");
                return;
            }
            List<Appliance> found = analysisService.findByPowerRange(min, max);
            results.getItems().setAll(found);
            countLbl.setText("Знайдено: " + found.size() + " прилад(ів)");
        });

        HBox rangeRow = new HBox(8,
                new Label("Від (Вт):"), minField,
                new Label("До (Вт):"), maxField,
                searchBtn);
        rangeRow.setPadding(new Insets(4, 0, 4, 0));

        VBox content = new VBox(10, header, rangeRow, errorLbl, results, countLbl);
        content.setPadding(new Insets(12));
        getDialogPane().setContent(content);
    }
}
