package ua.lviv.tariffs.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import ua.lviv.tariffs.analytics.TariffAnalytics;
import ua.lviv.tariffs.io.CsvFileManager;
import ua.lviv.tariffs.model.*;
import ua.lviv.tariffs.repository.TariffRepository;
import ua.lviv.tariffs.util.LoggerUtil;
import ua.lviv.tariffs.util.Generated;

import java.io.File;
import java.io.IOException;
import java.util.*;
import javafx.scene.chart.*;

@Generated
public class MainController {

    @FXML
    private TableView<Tariff> tariffTable;
    @FXML
    private TableColumn<Tariff, String> typeCol;
    @FXML
    private TableColumn<Tariff, String> nameCol;
    @FXML
    private TableColumn<Tariff, Double> feeCol;
    @FXML
    private TableColumn<Tariff, Integer> clientsCol;
    @FXML
    private TableColumn<Tariff, Integer> minutesCol;
    @FXML
    private TableColumn<Tariff, Double> dataCol;
    @FXML
    private TableColumn<Tariff, Integer> smsCol;
    @FXML
    private TableColumn<Tariff, String> networkCol;
    @FXML
    private TableColumn<Tariff, String> detailsCol;
    @FXML
    private TextField minMinutesField;
    @FXML
    private TextField maxMinutesField;
    @FXML
    private TextField minFeeField;
    @FXML
    private TextField maxFeeField;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> typeFilterBox;
    @FXML
    private ComboBox<String> sortByBox;
    @FXML
    private ToggleButton sortAscBtn;
    @FXML
    private ToggleButton sortDescBtn;
    @FXML
    private ComboBox<String> networkFilterBox;
    @FXML
    private TabPane mainTabPane;
    @FXML
    private PieChart typePieChart;
    @FXML
    private BarChart<String, Number> popularityBarChart;
    @FXML
    private Label totalClientsLabel;
    @FXML
    private Label avgFeeLabel;
    @FXML
    private Label countLabel;

    private TariffRepository repository;
    private final TariffAnalytics analytics = new TariffAnalytics();
    private final CsvFileManager csvManager = new CsvFileManager();
    private final ObservableList<Tariff> displayedTariffs = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupColumns();
        tariffTable.setItems(displayedTariffs);
        if (sortByBox != null) {
            sortByBox.getItems().addAll("Місячна плата", "Кількість клієнтів", "Кількість хвилин", "Об'єм інтернету");
            sortByBox.setValue("Місячна плата");
        }
        if (typeFilterBox != null) {
            typeFilterBox.getItems().addAll("Всі", "Prepaid", "Postpaid", "Unlimited");
            typeFilterBox.setValue("Всі");
        }
        if (networkFilterBox != null) {
            networkFilterBox.getItems().addAll("Всі", "GSM", "3G", "4G", "5G");
            networkFilterBox.setValue("Всі");
        }
    }

    public void init(TariffRepository repository) {
        this.repository = repository;
        refreshTable();
        LoggerUtil.userAction("MainController initialized");
    }

    private void setupColumns() {
        typeCol.setCellValueFactory(cell -> {
            Tariff t = cell.getValue();
            String type;
            if (t instanceof PrepaidTariff)
                type = "Prepaid";
            else if (t instanceof PostpaidTariff)
                type = "Postpaid";
            else if (t instanceof UnlimitedTariff)
                type = "Unlimited";
            else
                type = "Unknown";
            return new SimpleStringProperty(type);
        });
        typeCol.setCellFactory(col -> new javafx.scene.control.TableCell<Tariff, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    getStyleClass().removeAll("badge-prepaid", "badge-postpaid", "badge-unlimited");
                } else {
                    setText(item);
                    getStyleClass().removeAll("badge-prepaid", "badge-postpaid", "badge-unlimited");
                    switch (item) {
                        case "Prepaid" -> getStyleClass().add("badge-prepaid");
                        case "Postpaid" -> getStyleClass().add("badge-postpaid");
                        case "Unlimited" -> getStyleClass().add("badge-unlimited");
                    }
                }
            }
        });
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        feeCol.setCellValueFactory(new PropertyValueFactory<>("monthlyFee"));
        clientsCol.setCellValueFactory(new PropertyValueFactory<>("clients"));
        minutesCol.setCellValueFactory(new PropertyValueFactory<>("minutes"));
        dataCol.setCellValueFactory(new PropertyValueFactory<>("dataGb"));
        smsCol.setCellValueFactory(new PropertyValueFactory<>("sms"));
        networkCol.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().getNetwork().name().replaceFirst("^_", "")));
        detailsCol.setCellValueFactory(cell -> {
            Tariff t = cell.getValue();
            String details;
            if (t instanceof PrepaidTariff p)
                details = "Бонус: " + p.getTopUpBonusPercent() + "%";
            else if (t instanceof PostpaidTariff p)
                details = "Контракт: " + p.getContractMonths() + " міс.";
            else if (t instanceof UnlimitedTariff u)
                details = "Fair Use: " + u.getFairUseGb() + " ГБ | " + u.getThrottleMbps() + " Мбіт/с";
            else
                details = "";
            return new SimpleStringProperty(details);
        });
    }

    private void refreshTable() {
        onApplyFilters();
    }

    private void updateStats(int count) {
        int total = analytics.totalClients(repository);
        double avg = analytics.averageMonthlyFee(repository);
        totalClientsLabel.setText(String.valueOf(total));
        avgFeeLabel.setText(String.format(Locale.US, "%.2f грн", avg));
        countLabel.setText(String.valueOf(count));
    }

    @FXML
    private void onAdd() {
        new TariffDialog(null).showAndWait().ifPresent(t -> {
            repository.add(t);
            refreshTable();
            LoggerUtil.userAction("Tariff added: " + t.getName());
        });
    }

    @FXML
    private void onEdit() {
        Tariff selected = tariffTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Виберіть тариф для редагування");
            return;
        }
        new TariffDialog(selected).showAndWait().ifPresent(updated -> {
            repository.update(updated);
            refreshTable();
            LoggerUtil.userAction("Tariff updated: " + updated.getId());
        });
    }

    @FXML
    private void onDelete() {
        Tariff selected = tariffTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Виберіть тариф для видалення");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Видалити тариф \"" + selected.getName() + "\"?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                repository.remove(selected.getId());
                refreshTable();
                LoggerUtil.userAction("Tariff deleted: " + selected.getId());
            }
        });
    }

    @FXML
    private void onApplyFilters() {
        if (repository == null)
            return;

        List<Tariff> list = new ArrayList<>(repository.all());

        // 0. Live search by name
        if (searchField != null) {
            String query = searchField.getText().trim().toLowerCase();
            if (!query.isEmpty()) {
                list = list.stream()
                        .filter(t -> t.getName() != null && t.getName().toLowerCase().contains(query))
                        .toList();
            }
        }

        // 1. Filter by Type
        if (typeFilterBox != null) {
            String type = typeFilterBox.getValue();
            if (type != null && !"Всі".equals(type)) {
                list = list.stream()
                        .filter(t -> {
                            if ("Prepaid".equals(type))
                                return t instanceof PrepaidTariff;
                            if ("Postpaid".equals(type))
                                return t instanceof PostpaidTariff;
                            if ("Unlimited".equals(type))
                                return t instanceof UnlimitedTariff;
                            return true;
                        })
                        .toList();
            }
        }

        // 2. Filter by Network
        if (networkFilterBox != null) {
            String net = networkFilterBox.getValue();
            if (net != null && !"Всі".equals(net)) {
                list = list.stream()
                        .filter(t -> t.getNetwork() != null
                                && t.getNetwork().name().replaceFirst("^_", "").equals(net))
                        .toList();
            }
        }

        // 3. Filter by Minutes Range
        if (minMinutesField != null && maxMinutesField != null) {
            String minStr = minMinutesField.getText().trim();
            String maxStr = maxMinutesField.getText().trim();
            if (!minStr.isEmpty()) {
                try {
                    int min = Integer.parseInt(minStr);
                    list = list.stream().filter(t -> t.getMinutes() >= min).toList();
                } catch (NumberFormatException ignored) {
                }
            }
            if (!maxStr.isEmpty()) {
                try {
                    int max = Integer.parseInt(maxStr);
                    list = list.stream().filter(t -> t.getMinutes() <= max).toList();
                } catch (NumberFormatException ignored) {
                }
            }
        }

        // 4. Filter by Fee Range
        if (minFeeField != null && maxFeeField != null) {
            String minStr = minFeeField.getText().trim();
            String maxStr = maxFeeField.getText().trim();
            if (!minStr.isEmpty()) {
                try {
                    double min = Double.parseDouble(minStr);
                    list = list.stream().filter(t -> t.getMonthlyFee() >= min).toList();
                } catch (NumberFormatException ignored) {
                }
            }
            if (!maxStr.isEmpty()) {
                try {
                    double max = Double.parseDouble(maxStr);
                    list = list.stream().filter(t -> t.getMonthlyFee() <= max).toList();
                } catch (NumberFormatException ignored) {
                }
            }
        }

        // 5. Sort list
        if (sortByBox != null) {
            String sortBy = sortByBox.getValue();
            boolean isAsc = sortAscBtn == null || sortAscBtn.isSelected();

            Comparator<Tariff> comp = null;
            if ("Місячна плата".equals(sortBy)) {
                comp = Comparator.comparingDouble(Tariff::getMonthlyFee);
            } else if ("Кількість клієнтів".equals(sortBy)) {
                comp = Comparator.comparingInt(Tariff::getClients);
            } else if ("Кількість хвилин".equals(sortBy)) {
                comp = Comparator.comparingInt(Tariff::getMinutes);
            } else if ("Об'єм інтернету".equals(sortBy)) {
                comp = Comparator.comparingDouble(Tariff::getDataGb);
            }

            if (comp != null) {
                if (!isAsc) {
                    comp = comp.reversed();
                }
                List<Tariff> modifiable = new ArrayList<>(list);
                modifiable.sort(comp);
                list = modifiable;
            }
        }

        displayedTariffs.setAll(list);
        updateStats(list.size());
        LoggerUtil.userAction("Filters and sorting applied");
    }

    @FXML
    private void onResetAllFilters() {
        if (searchField != null)
            searchField.clear();
        if (minMinutesField != null)
            minMinutesField.clear();
        if (maxMinutesField != null)
            maxMinutesField.clear();
        if (minFeeField != null)
            minFeeField.clear();
        if (maxFeeField != null)
            maxFeeField.clear();
        if (typeFilterBox != null)
            typeFilterBox.setValue("Всі");
        if (networkFilterBox != null)
            networkFilterBox.setValue("Всі");
        if (sortByBox != null)
            sortByBox.setValue("Місячна плата");
        if (sortAscBtn != null)
            sortAscBtn.setSelected(true);
        refreshTable();
        LoggerUtil.userAction("All filters reset");
    }

    @FXML
    private void onImportCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Оберіть CSV файл");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = chooser.showOpenDialog(tariffTable.getScene().getWindow());
        if (file == null)
            return;
        try {
            csvManager.loadTariffs(repository, file.getAbsolutePath());
            refreshTable();
            showInfo("Імпортовано з " + file.getName());
            LoggerUtil.userAction("CSV imported: " + file.getAbsolutePath());
        } catch (IOException e) {
            showAlert("Помилка читання: " + e.getMessage());
            LoggerUtil.error("CSV import failed", e);
        }
    }

    @FXML
    private void onExportCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Зберегти CSV");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        chooser.setInitialFileName("tariffs.csv");
        File file = chooser.showSaveDialog(tariffTable.getScene().getWindow());
        if (file == null)
            return;
        try {
            csvManager.saveTariffs(repository, file.getAbsolutePath());
            showInfo("Збережено у " + file.getName());
            LoggerUtil.userAction("CSV exported: " + file.getAbsolutePath());
        } catch (IOException e) {
            showAlert("Помилка запису: " + e.getMessage());
            LoggerUtil.error("CSV export failed", e);
        }
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    @FXML
    private void onRefreshCharts() {
        if (repository == null)
            return;
        Tab selectedTab = mainTabPane.getSelectionModel().getSelectedItem();
        if (selectedTab != null && "📊  Графічна аналітика".equals(selectedTab.getText())) {
            Collection<Tariff> list = repository.all();

            // 1. Populating PieChart
            long prepaidCount = list.stream().filter(t -> t instanceof PrepaidTariff).count();
            long postpaidCount = list.stream().filter(t -> t instanceof PostpaidTariff).count();
            long unlimitedCount = list.stream().filter(t -> t instanceof UnlimitedTariff).count();

            typePieChart.getData().clear();
            if (prepaidCount > 0) {
                typePieChart.getData().add(new PieChart.Data("Prepaid (" + prepaidCount + ")", prepaidCount));
            }
            if (postpaidCount > 0) {
                typePieChart.getData().add(new PieChart.Data("Postpaid (" + postpaidCount + ")", postpaidCount));
            }
            if (unlimitedCount > 0) {
                typePieChart.getData().add(new PieChart.Data("Unlimited (" + unlimitedCount + ")", unlimitedCount));
            }

            // 2. Populating BarChart (Popularity)
            popularityBarChart.setAnimated(false);
            CategoryAxis xAxis = (CategoryAxis) popularityBarChart.getXAxis();
            xAxis.setAnimated(false);
            xAxis.getCategories().clear();
            popularityBarChart.getData().clear();

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            for (Tariff t : list) {
                series.getData().add(new XYChart.Data<>(t.getName(), t.getClients()));
            }

            // Set rotated labels for readability
            xAxis.setTickLabelRotation(-40);

            popularityBarChart.getData().add(series);

            LoggerUtil.userAction("Analytics charts refreshed");
        }
    }
}
