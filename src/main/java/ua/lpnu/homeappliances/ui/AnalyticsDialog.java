package ua.lpnu.homeappliances.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import ua.lpnu.homeappliances.model.Appliance;

import java.util.*;
import java.util.stream.Collectors;

import ua.lpnu.homeappliances.util.Generated;

/**
 * Analytics dialog showing appliance distribution, power statistics,
 * and top-3 rankings by power consumption.
 */
@Generated
public class AnalyticsDialog extends Dialog<Void> {

    public AnalyticsDialog(List<Appliance> items) {
        setTitle("📊 Аналітика квартири");
        initModality(Modality.APPLICATION_MODAL);
        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        getDialogPane().setPrefSize(760, 560);
        getDialogPane().setStyle("-fx-background-color: #f3f4f9;");

        if (items.isEmpty()) {
            getDialogPane().setContent(new Label("Немає даних для аналізу. Додайте прилади."));
            return;
        }

        // ── Pie chart by type ──────────────────────────────────────────────
        Map<String, Long> byType = items.stream()
                .collect(Collectors.groupingBy(Appliance::getApplianceType, Collectors.counting()));

        PieChart pieType = new PieChart(FXCollections.observableArrayList(
                byType.entrySet().stream()
                        .map(e -> new PieChart.Data(e.getKey() + " (" + e.getValue() + ")", e.getValue()))
                        .toList()));
        pieType.setTitle("Розподіл за типом");
        pieType.setPrefSize(360, 320);
        pieType.setLabelsVisible(true);

        // ── Pie chart by room ──────────────────────────────────────────────
        Map<String, Long> byRoom = items.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getRoom().getDisplayName(), Collectors.counting()));

        PieChart pieRoom = new PieChart(FXCollections.observableArrayList(
                byRoom.entrySet().stream()
                        .map(e -> new PieChart.Data(e.getKey() + " (" + e.getValue() + ")", e.getValue()))
                        .toList()));
        pieRoom.setTitle("Розподіл за кімнатою");
        pieRoom.setPrefSize(360, 320);
        pieRoom.setLabelsVisible(true);

        // ── Top-3 panels ───────────────────────────────────────────────────
        VBox topPower = topPanel("⚡ Топ-3 найпотужніших (Вт)",
                items.stream().sorted(Comparator.comparingDouble(Appliance::getPowerWatts).reversed())
                        .limit(3).toList(),
                a -> String.format("%.0f Вт", a.getPowerWatts()));

        VBox topKwh = topPanel("💡 Топ-3 за споживанням (кВт/год)",
                items.stream().sorted(Comparator.comparingDouble(Appliance::getHourlyConsumptionKwh).reversed())
                        .limit(3).toList(),
                a -> String.format("%.3f кВт/год", a.getHourlyConsumptionKwh()));

        // ── Stats card ─────────────────────────────────────────────────────
        long pluggedCount = items.stream().filter(Appliance::isPluggedIn).count();
        double totalPluggedPower = items.stream().filter(Appliance::isPluggedIn)
                .mapToDouble(Appliance::getPowerWatts).sum();
        double avgPower = items.stream().mapToDouble(Appliance::getPowerWatts).average().orElse(0);

        Label statsLabel = new Label(String.format(
                "Всього приладів: %d\nУвімкнено: %d\n"
                        + "Поточне споживання: %.0f Вт\nСередня потужність: %.1f Вт",
                items.size(), pluggedCount, totalPluggedPower, avgPower));
        statsLabel.setStyle("-fx-font-size: 12px;");
        VBox statsCard = styledCard("📈 Загальна статистика", statsLabel);

        // ── Layout ─────────────────────────────────────────────────────────
        HBox charts = new HBox(10, pieType, pieRoom);
        charts.setAlignment(Pos.CENTER);
        HBox tops = new HBox(10, topPower, topKwh, statsCard);
        tops.setAlignment(Pos.TOP_LEFT);

        VBox content = new VBox(10, charts, tops);
        content.setPadding(new Insets(10));
        getDialogPane().setContent(content);
    }

    private VBox topPanel(String title, List<Appliance> top,
                          java.util.function.Function<Appliance, String> valueFn) {
        Label titleLbl = new Label(title);
        titleLbl.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        VBox box = new VBox(4, titleLbl);
        for (int i = 0; i < top.size(); i++) {
            Appliance a = top.get(i);
            Label lbl = new Label((i + 1) + ". " + a.getName() + " — " + valueFn.apply(a));
            lbl.setStyle("-fx-font-size: 11px;");
            box.getChildren().add(lbl);
        }
        box.setStyle("-fx-background-color: white; -fx-padding: 10; "
                + "-fx-background-radius: 8; -fx-border-color: #c5cae9; -fx-border-radius: 8;");
        box.setPrefWidth(220);
        return box;
    }

    private VBox styledCard(String title, Label content) {
        Label titleLbl = new Label(title);
        titleLbl.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        VBox box = new VBox(6, titleLbl, content);
        box.setStyle("-fx-background-color: white; -fx-padding: 10; "
                + "-fx-background-radius: 8; -fx-border-color: #c5cae9; -fx-border-radius: 8;");
        box.setPrefWidth(220);
        return box;
    }
}
