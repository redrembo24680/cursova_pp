package ua.lpnu.homeappliances.ui;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.homeappliances.model.*;
import ua.lpnu.homeappliances.service.ApartmentService;
import ua.lpnu.homeappliances.service.PowerAnalysisService;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

import ua.lpnu.homeappliances.util.Generated;

/**
 * Main JavaFX window for the Home Appliances application.
 */
@Generated
public class MainWindow {

    private static final Logger logger = LogManager.getLogger(MainWindow.class);

    private final ApartmentService service;
    private final PowerAnalysisService analysisService;
    private ObservableList<Appliance> masterList;
    private FilteredList<Appliance> filteredList;
    private TableView<Appliance> tableView;
    private Label statusLabel;
    private Label powerValueLabel;
    private Label limitValueLabel;
    private ProgressBar powerBar;
    private Label countLabel;
    private Label pluggedCountLabel;
    private ComboBox<String> typeFilter;
    private ComboBox<String> roomFilter;
    private ComboBox<String> statusFilter;
    private TextField searchField;
    private Stage primaryStage;
    private Button sortBtn;
    private boolean sortAscending = true;

    public MainWindow(ApartmentService service, PowerAnalysisService analysisService) {
        this.service = service;
        this.analysisService = analysisService;
    }

    public void show(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("🏠 Розумний дім — Облік електроприладів");
        applyWindowIcon(stage);

        BorderPane root = new BorderPane();
        root.setTop(buildToolbar());
        root.setLeft(buildSummaryPanel());
        root.setCenter(buildCenterPane());
        root.setBottom(buildStatusBar());

        Scene scene = new Scene(root, 1150, 680);
        try {
            scene.getStylesheets().add(
                    getClass().getResource("/styles.css").toExternalForm());
        } catch (Exception e) {
            logger.warn("Could not load styles.css: {}", e.getMessage());
        }

        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
        refreshAll();
    }

    private void applyWindowIcon(Stage stage) {
        try (InputStream iconStream = getClass().getResourceAsStream("/app-icon.png")) {
            if (iconStream != null) {
                stage.getIcons().add(new Image(iconStream));
            } else {
                logger.warn("Could not load app-icon.png from resources");
            }
        } catch (Exception e) {
            logger.warn("Could not apply app icon: {}", e.getMessage());
        }
    }

    // ── Toolbar ───────────────────────────────────────────────────────────────

    private HBox buildToolbar() {
        Button addBtn      = styledBtn("➕ Додати",   "#2e7d32");
        Button editBtn     = styledBtn("✏️ Редагувати","#1565c0");
        Button deleteBtn   = styledBtn("🗑️ Видалити", "#b71c1c");
        Button plugBtn     = styledBtn("🔌 Вкл/Вимк", "#6a1b9a");
        sortBtn = styledBtn("⬆️ Сортувати за потужністю", "#00695c");
        Button searchBtn   = styledBtn("🔍 Пошук за потужністю",    "#e65100");
        Button analyticsBtn= styledBtn("📊 Аналітика", "#4527a0");
        Button settingsBtn = styledBtn("⚙️ Налаштування", "#37474f");

        addBtn.setOnAction(e -> handleAdd());
        editBtn.setOnAction(e -> handleEdit());
        deleteBtn.setOnAction(e -> handleDelete());
        plugBtn.setOnAction(e -> handleTogglePlug());
        sortBtn.setOnAction(e -> handleSortByPower());
        searchBtn.setOnAction(e -> handleSearch());
        analyticsBtn.setOnAction(e -> handleAnalytics());
        settingsBtn.setOnAction(e -> handleSettings());

        Separator sep1 = new Separator(); sep1.setOrientation(javafx.geometry.Orientation.VERTICAL);
        Separator sep2 = new Separator(); sep2.setOrientation(javafx.geometry.Orientation.VERTICAL);
        Separator sep3 = new Separator(); sep3.setOrientation(javafx.geometry.Orientation.VERTICAL);

        HBox toolbar = new HBox(6, addBtn, editBtn, deleteBtn, sep1,
                plugBtn, sep2, sortBtn, searchBtn, sep3, analyticsBtn, settingsBtn);
        toolbar.setPadding(new Insets(10, 14, 10, 14));
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setStyle("-fx-background-color: #1A237E; -fx-border-color: #0D1642; -fx-border-width: 0 0 3 0; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 8, 0, 0, 3);");
        return toolbar;
    }

    // ── Summary panel ─────────────────────────────────────────────────────────

    private VBox buildSummaryPanel() {
        VBox panel = new VBox(14);
        panel.setPadding(new Insets(18, 14, 18, 14));
        panel.setPrefWidth(230);
        panel.getStyleClass().add("summary-panel");

        Label title = new Label("🏠 Розумний дім");
        title.getStyleClass().add("home-title");

        powerValueLabel = new Label("0 Вт");
        powerValueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        powerValueLabel.setTextFill(Color.web("#1DE9B6"));

        limitValueLabel = new Label("з 3500 Вт");
        limitValueLabel.setTextFill(Color.web("rgba(255,255,255,0.6)"));
        limitValueLabel.setFont(Font.font("Segoe UI", 11));

        powerBar = new ProgressBar(0);
        powerBar.setPrefWidth(200);
        powerBar.setPrefHeight(10);
        powerBar.getStyleClass().add("power-bar");

        countLabel = new Label("Всього приладів: 0");
        countLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: rgba(255,255,255,0.75);");
        pluggedCountLabel = new Label("Увімкнено: 0");
        pluggedCountLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #80CBC4;");

        Separator sep = new Separator();

        Label tipLabel = new Label("Позначте прилад \u2713\nта натисніть потрібну\nкнопку на панелі.");
        tipLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: rgba(255,255,255,0.45);");
        tipLabel.setWrapText(true);

        panel.getChildren().addAll(
                title,
                card("⚡ Споживана потужність", powerValueLabel),
                limitValueLabel, powerBar, sep,
                countLabel, pluggedCountLabel,
                new Separator(), tipLabel
        );
        return panel;
    }

    private VBox card(String title, Label valueLabel) {
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 11px; -fx-text-fill: rgba(255,255,255,0.55);");
        VBox box = new VBox(3, t, valueLabel);
        box.setStyle("-fx-background-color: rgba(255,255,255,0.07); -fx-padding: 10; -fx-background-radius: 8;");
        return box;
    }

    // ── Center pane (filters + table) ─────────────────────────────────────────

    private VBox buildCenterPane() {
        VBox center = new VBox(0);
        center.getChildren().addAll(buildFilterBar(), buildTable());
        VBox.setVgrow(tableView, Priority.ALWAYS);
        return center;
    }

    private HBox buildFilterBar() {
        typeFilter = new ComboBox<>();
        typeFilter.getItems().addAll("Всі типи", "Кухонний", "Кліматичний", "Розважальний", "Освітлення");
        typeFilter.setValue("Всі типи");

        roomFilter = new ComboBox<>();
        roomFilter.getItems().add("Всі кімнати");
        for (Room r : Room.values()) roomFilter.getItems().add(r.getDisplayName());
        roomFilter.setValue("Всі кімнати");

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("Всі", "Увімкнено", "Вимкнено");
        statusFilter.setValue("Всі");

        searchField = new TextField();
        searchField.setPromptText("🔎 Пошук за назвою...");
        searchField.setPrefWidth(200);

        typeFilter.valueProperty().addListener((o, old, nw) -> applyFilters());
        roomFilter.valueProperty().addListener((o, old, nw) -> applyFilters());
        statusFilter.valueProperty().addListener((o, old, nw) -> applyFilters());
        searchField.textProperty().addListener((o, old, nw) -> applyFilters());

        Button clearBtn = new Button("✖ Очистити");
        clearBtn.setStyle("-fx-background-color: #EF5350; -fx-text-fill: white; -fx-background-radius: 14; -fx-border-radius: 14; -fx-padding: 4 12; -fx-font-size: 11px; -fx-cursor: hand;");
        clearBtn.setOnMouseEntered(e -> clearBtn.setStyle("-fx-background-color: #E53935; -fx-text-fill: white; -fx-background-radius: 14; -fx-border-radius: 14; -fx-padding: 4 12; -fx-font-size: 11px; -fx-cursor: hand;"));
        clearBtn.setOnMouseExited(e -> clearBtn.setStyle("-fx-background-color: #EF5350; -fx-text-fill: white; -fx-background-radius: 14; -fx-border-radius: 14; -fx-padding: 4 12; -fx-font-size: 11px; -fx-cursor: hand;"));
        clearBtn.setOnAction(e -> { typeFilter.setValue("Всі типи"); roomFilter.setValue("Всі кімнати");
            statusFilter.setValue("Всі"); searchField.clear(); });

        Label typeLabel = new Label("Тип:"); typeLabel.setStyle("-fx-text-fill: #757575; -fx-font-size: 12px;");
        Label roomLabel = new Label("Кімната:"); roomLabel.setStyle("-fx-text-fill: #757575; -fx-font-size: 12px;");
        Label statusLbl = new Label("Стан:"); statusLbl.setStyle("-fx-text-fill: #757575; -fx-font-size: 12px;");

        HBox bar = new HBox(8, typeLabel, typeFilter,
                roomLabel, roomFilter,
                statusLbl, statusFilter,
                searchField, clearBtn);
        bar.setPadding(new Insets(9, 14, 9, 14));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("filter-bar");
        return bar;
    }

    @SuppressWarnings("unchecked")
    private TableView<Appliance> buildTable() {
        tableView = new TableView<>();
        tableView.setPlaceholder(new Label("Приладів не знайдено. Додайте перший прилад кнопкою «➕ Додати»."));
        tableView.setSelectionModel(null);  // Disable default selection

        // ✓ Checkbox column for selection
        TableColumn<Appliance, Boolean> checkCol = new TableColumn<>("✓");
        checkCol.setCellValueFactory(d -> new SimpleBooleanProperty(d.getValue().isSelected()));
        checkCol.setCellFactory(col -> new TableCell<Appliance, Boolean>() {
            private final CheckBox checkBox = new CheckBox();
            {
                checkBox.setOnAction(e -> {
                    Appliance item = getTableView().getItems().get(getIndex());
                    item.setSelected(checkBox.isSelected());
                });
            }
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    checkBox.setSelected(item != null && item);
                    setGraphic(checkBox);
                }
            }
        });
        checkCol.setPrefWidth(50);

        TableColumn<Appliance, String> typeCol = new TableColumn<>("Тип");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getApplianceType()));
        typeCol.setPrefWidth(120);

        TableColumn<Appliance, String> nameCol = new TableColumn<>("Назва");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        nameCol.setPrefWidth(180);

        TableColumn<Appliance, String> brandCol = new TableColumn<>("Бренд");
        brandCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBrand()));
        brandCol.setPrefWidth(120);

        TableColumn<Appliance, Number> powerCol = new TableColumn<>("Потужність (Вт)");
        powerCol.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getPowerWatts()));
        powerCol.setPrefWidth(140);

        TableColumn<Appliance, String> roomCol = new TableColumn<>("Кімната");
        roomCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRoom().getDisplayName()));
        roomCol.setPrefWidth(130);

        TableColumn<Appliance, String> statusCol = new TableColumn<>("Стан");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().isPluggedIn() ? "🔌 Увімкнено" : "⭕ Вимкнено"));
        statusCol.setPrefWidth(120);

        tableView.getColumns().addAll(checkCol, typeCol, nameCol, brandCol, powerCol, roomCol, statusCol);

        // Highlight plugged-in rows
        tableView.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Appliance item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.isSelected()) {
                    setStyle("-fx-background-color: #C5CAE9;");
                } else if (item.isPluggedIn()) {
                    setStyle("-fx-background-color: #E8F5E9;");
                } else {
                    setStyle("");
                }
            }
        });

        masterList = FXCollections.observableArrayList();
        filteredList = new FilteredList<>(masterList, p -> true);
        tableView.setItems(filteredList);

        // Double-click to edit
        tableView.setOnMouseClicked(e -> { if (e.getClickCount() == 2) handleEdit(); });
        return tableView;
    }

    // ── Status bar ────────────────────────────────────────────────────────────

    private HBox buildStatusBar() {
        statusLabel = new Label("Готово");
        statusLabel.setStyle("-fx-text-fill: #616161;");
        HBox bar = new HBox(statusLabel);
        bar.setPadding(new Insets(5, 14, 5, 14));
        bar.getStyleClass().add("status-bar");
        return bar;
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    private void refreshAll() {
        List<Appliance> all = service.listAll();
        masterList.setAll(all);
        updateSummary(all);
        applyFilters();
    }

    private void updateSummary(List<Appliance> all) {
        double current = service.getApartment().getCurrentPowerWatts();
        double max     = service.getApartment().getMaxPowerWatts();
        long plugged   = all.stream().filter(Appliance::isPluggedIn).count();

        powerValueLabel.setText(String.format("%.0f Вт", current));
        limitValueLabel.setText(String.format("з %.0f Вт", max));
        double ratio = max > 0 ? current / max : 0;
        powerBar.setProgress(Math.min(ratio, 1.0));
        powerBar.getStyleClass().removeAll("power-bar", "power-bar-warn", "power-bar-critical");
        if (ratio > 0.9) {
            powerBar.getStyleClass().add("power-bar-critical");
            powerValueLabel.setTextFill(Color.web("#FF5252"));
        } else if (ratio > 0.7) {
            powerBar.getStyleClass().add("power-bar-warn");
            powerValueLabel.setTextFill(Color.web("#FFD740"));
        } else {
            powerBar.getStyleClass().add("power-bar");
            powerValueLabel.setTextFill(Color.web("#1DE9B6"));
        }
        countLabel.setText("Всього приладів: " + all.size());
        pluggedCountLabel.setText("Увімкнено: " + plugged);
        statusLabel.setText(String.format("Приладів: %d  |  Увімкнено: %d  |  Потужність: %.0f / %.0f Вт",
                all.size(), plugged, current, max));
    }

    private void applyFilters() {
        String type   = typeFilter.getValue();
        String room   = roomFilter.getValue();
        String status = statusFilter.getValue();
        String search = searchField.getText().toLowerCase();

        filteredList.setPredicate(a -> {
            if (!"Всі типи".equals(type) && !a.getApplianceType().equals(type)) return false;
            if (!"Всі кімнати".equals(room) && !a.getRoom().getDisplayName().equals(room)) return false;
            if ("Увімкнено".equals(status) && !a.isPluggedIn()) return false;
            if ("Вимкнено".equals(status) && a.isPluggedIn()) return false;
            if (!search.isEmpty() && !a.getName().toLowerCase().contains(search)
                    && !a.getBrand().toLowerCase().contains(search)) return false;
            return true;
        });
    }

    // ── Handlers ─────────────────────────────────────────────────────────────

    private void handleAdd() {
        ApplianceDialog dialog = new ApplianceDialog(null);
        dialog.showAndWait().ifPresent(a -> {
            service.register(a);
            refreshAll();
            logger.info("UI: added appliance '{}'", a.getName());
        });
    }

    private void handleEdit() {
        Appliance selected = getFirstSelectedAppliance();
        if (selected == null) { showInfo("Виберіть прилад для редагування."); return; }
        ApplianceDialog dialog = new ApplianceDialog(selected);
        dialog.showAndWait().ifPresent(updated -> {
            updated.setId(selected.getId());
            service.modify(selected, updated);
            refreshAll();
        });
    }

    private void handleDelete() {
        Appliance selected = getFirstSelectedAppliance();
        if (selected == null) { showInfo("Виберіть прилад для видалення."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Видалити «" + selected.getName() + "»?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Підтвердження видалення");
        confirm.setHeaderText(null);
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            service.deregister(selected);
            refreshAll();
        }
    }

    private void handleTogglePlug() {
        Appliance selected = getFirstSelectedAppliance();
        if (selected == null) { showInfo("Виберіть прилад для зміни стану."); return; }
        if (selected.isPluggedIn()) {
            service.disconnect(selected);
        } else {
            boolean ok = service.connect(selected);
            if (!ok) {
                showWarning("Неможливо увімкнути прилад!\n"
                        + String.format("Ліміт потужності: %.0f Вт\nПоточне споживання: %.0f Вт\nПрилад: %.0f Вт",
                        service.getApartment().getMaxPowerWatts(),
                        service.getApartment().getCurrentPowerWatts(),
                        selected.getPowerWatts()));
            }
        }
        refreshAll();
    }

    /**
     * Find the first appliance with checkbox selected.
     */
    private Appliance getFirstSelectedAppliance() {
        for (Appliance app : masterList) {
            if (app.isSelected()) {
                app.setSelected(false);  // Deselect after using
                return app;
            }
        }
        return null;
    }

    private void handleSortByPower() {
        List<Appliance> sorted = analysisService.sortByPower(sortAscending);
        masterList.setAll(sorted);
        applyFilters();
        statusLabel.setText("Відсортовано за потужністю "
                + (sortAscending ? "(від меншого до більшого)" : "(від більшого до меншого)")
                + " (" + sorted.size() + " приладів)");

        sortAscending = !sortAscending;
        updateSortButtonText();
    }

    private void updateSortButtonText() {
        if (sortBtn != null) {
            sortBtn.setText(sortAscending
                    ? "⬆️ Сортувати за потужністю"
                    : "⬇️ Сортувати за потужністю");
        }
    }

    private void handleSearch() {
        SearchDialog dialog = new SearchDialog(analysisService);
        dialog.showAndWait();
    }

    private void handleAnalytics() {
        new AnalyticsDialog(service.listAll()).showAndWait();
    }

    private void handleSettings() {
        ApartmentSettingsDialog dialog = new ApartmentSettingsDialog(service.getApartment());
        dialog.showAndWait().ifPresent(newMax -> {
            service.getApartment().setMaxPowerWatts(newMax);
            service.saveConfiguration();
            refreshAll();
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Button styledBtn(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle(String.format(
                "-fx-background-color: %s; -fx-text-fill: white; "
                        + "-fx-background-radius: 18; -fx-border-radius: 18;"
                        + "-fx-padding: 6 14 6 14; -fx-font-size: 12px; -fx-font-weight: bold;"
                        + "-fx-cursor: hand;",
                color));
        btn.setOnMouseEntered(e -> btn.setStyle(String.format(
                "-fx-background-color: derive(%s, 15%%); -fx-text-fill: white; "
                        + "-fx-background-radius: 18; -fx-border-radius: 18;"
                        + "-fx-padding: 6 14 6 14; -fx-font-size: 12px; -fx-font-weight: bold;"
                        + "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 6, 0, 0, 2);",
                color)));
        btn.setOnMouseExited(e -> btn.setStyle(String.format(
                "-fx-background-color: %s; -fx-text-fill: white; "
                        + "-fx-background-radius: 18; -fx-border-radius: 18;"
                        + "-fx-padding: 6 14 6 14; -fx-font-size: 12px; -fx-font-weight: bold;"
                        + "-fx-cursor: hand;",
                color)));
        return btn;
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void showWarning(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
