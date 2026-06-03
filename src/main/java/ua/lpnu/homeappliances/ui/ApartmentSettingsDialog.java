package ua.lpnu.homeappliances.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import ua.lpnu.homeappliances.model.Apartment;

import ua.lpnu.homeappliances.util.Generated;

/**
 * Dialog for editing apartment circuit-breaker power limit.
 * Returns the new maximum power value in Watts.
 */
@Generated
public class ApartmentSettingsDialog extends Dialog<Double> {

    public ApartmentSettingsDialog(Apartment apartment) {
        setTitle("⚙️ Налаштування квартири");
        initModality(Modality.APPLICATION_MODAL);
        getDialogPane().setStyle("-fx-background-color: #f3f4f9;");

        ButtonType saveBtn = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        Label header = new Label("Налаштування автоматичного вимикача");
        header.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        Label infoLabel = new Label(
                "Максимальна потужність визначає поріг автоматичного вимикача.\n"
                        + "Стандартне значення для квартири: 3500 Вт (16 А при 220 В).");
        infoLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #546e7a;");
        infoLabel.setWrapText(true);

        TextField maxPowerField = new TextField(String.valueOf(apartment.getMaxPowerWatts()));
        maxPowerField.setPrefWidth(150);
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #c62828;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12, 0, 0, 0));
        grid.add(new Label("Ліміт потужності (Вт):"), 0, 0);
        grid.add(maxPowerField, 1, 0);
        grid.add(errorLabel, 1, 1);

        VBox content = new VBox(10, header, infoLabel, grid);
        content.setPadding(new Insets(12));
        getDialogPane().setContent(content);

        setResultConverter(btn -> {
            if (btn == saveBtn) {
                try {
                    double val = Double.parseDouble(maxPowerField.getText().trim());
                    if (val <= 0) throw new NumberFormatException();
                    return val;
                } catch (NumberFormatException e) {
                    errorLabel.setText("Введіть коректне значення > 0.");
                    return null;
                }
            }
            return null;
        });
    }
}
