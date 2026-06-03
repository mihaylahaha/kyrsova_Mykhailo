package ua.lviv.tariffs.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import ua.lviv.tariffs.model.*;
import ua.lviv.tariffs.util.Generated;

@Generated
public class TariffDialog extends Dialog<Tariff> {

    private final Tariff existing;

    private final TextField nameField     = new TextField();
    private final TextField feeField      = new TextField();
    private final TextField clientsField  = new TextField();
    private final TextField minutesField  = new TextField();
    private final TextField dataField     = new TextField();
    private final TextField smsField      = new TextField();
    private final ComboBox<NetworkType> networkBox = new ComboBox<>();
    private final ComboBox<String>      typeBox    = new ComboBox<>();

    private final TextField extra1Field = new TextField();
    private final TextField extra2Field = new TextField();
    private final Label     extra1Label = new Label();
    private final Label     extra2Label = new Label();

    public TariffDialog(Tariff existing) {
        this.existing = existing;

        // load stylesheet
        String css = getClass().getResource("/ua/lviv/tariffs/ui/styles.css").toExternalForm();
        getDialogPane().getStylesheets().add(css);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        networkBox.getItems().addAll(NetworkType.values());
        networkBox.setValue(NetworkType.GSM);
        networkBox.getStyleClass().add("form-combo");

        typeBox.getItems().addAll("PREPAID", "POSTPAID", "UNLIMITED");
        typeBox.setValue("PREPAID");
        typeBox.getStyleClass().add("form-combo");

        applyFieldStyles();
        VBox content = new VBox();
        content.getChildren().addAll(buildHeader(), buildForm());
        getDialogPane().setContent(content);
        getDialogPane().setPrefWidth(420);

        if (existing != null) populateFields();
        else {
            feeField.setText("0.0");
            clientsField.setText("0");
            minutesField.setText("0");
            dataField.setText("0.0");
            smsField.setText("0");
        }
        typeBox.setOnAction(e -> updateExtraRows());
        updateExtraRows();

        Button okBtn = (Button) getDialogPane().lookupButton(ButtonType.OK);
        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            if (!validate()) e.consume();
        });
        setResultConverter(btn -> btn == ButtonType.OK ? buildTariff() : null);
    }

    // ── dark gradient header ────────────────────────────────────────────────────

    private HBox buildHeader() {
        String typeName = existing == null ? "Новий тариф"
                : "Редагувати: " + existing.getName();
        String sub = existing == null
                ? "Оберіть тип і заповніть параметри"
                : "Тип: " + resolveTypeName(existing);

        Label title = new Label(typeName);
        title.getStyleClass().add("dialog-title");

        Label subtitle = new Label(sub);
        subtitle.getStyleClass().add("dialog-subtitle");

        VBox texts = new VBox(3, title, subtitle);
        texts.setAlignment(Pos.CENTER_LEFT);

        HBox header = new HBox(texts);
        header.getStyleClass().add("dialog-header");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 20, 14, 20));
        return header;
    }

    // ── form ────────────────────────────────────────────────────────────────────

    private VBox buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16, 20, 12, 20));

        int row = 0;

        // Тип
        if (existing != null) {
            grid.add(lbl("Тип"), 0, row);
            Label fixed = new Label(resolveTypeName(existing));
            fixed.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#334155;");
            grid.add(fixed, 1, row++);
        } else {
            grid.add(lbl("Тип"), 0, row);
            grid.add(typeBox, 1, row++);
        }

        // Common fields
        grid.add(lbl("Назва"),         0, row); grid.add(nameField,    1, row++);
        grid.add(lbl("Місячна плата, грн"), 0, row); grid.add(feeField, 1, row++);
        grid.add(lbl("Клієнтів"),      0, row); grid.add(clientsField, 1, row++);
        grid.add(lbl("Хвилин"),        0, row); grid.add(minutesField, 1, row++);
        grid.add(lbl("Інтернет, ГБ"),  0, row); grid.add(dataField,    1, row++);
        grid.add(lbl("SMS"),           0, row); grid.add(smsField,     1, row++);
        grid.add(lbl("Мережа"),        0, row); grid.add(networkBox,   1, row++);

        // divider
        Label divLabel = new Label("ПАРАМЕТРИ ТАРИФУ");
        divLabel.getStyleClass().add("form-divider-label");
        HBox divider = new HBox(divLabel);
        divider.getStyleClass().add("form-divider");
        divider.setPadding(new Insets(6, 0, 6, 0));
        grid.add(divider, 0, row++, 2, 1);

        // Extra fields
        extra1Label.getStyleClass().add("form-label");
        grid.add(extra1Label, 0, row); grid.add(extra1Field, 1, row++);

        extra2Label.getStyleClass().add("form-label");
        grid.add(extra2Label, 0, row); grid.add(extra2Field, 1, row);

        VBox wrapper = new VBox(grid);
        wrapper.setStyle("-fx-background-color: white;");
        return wrapper;
    }

    private Label lbl(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("form-label");
        return l;
    }

    private void applyFieldStyles() {
        for (TextField f : new TextField[]{
                nameField, feeField, clientsField, minutesField,
                dataField, smsField, extra1Field, extra2Field}) {
            f.getStyleClass().add("form-field");
        }
        nameField.setPromptText("Наприклад: Старт 300");
        feeField.setPromptText("99.00");
        clientsField.setPromptText("0");
        minutesField.setPromptText("0");
        dataField.setPromptText("0.0");
        smsField.setPromptText("0");
    }

    private void updateExtraRows() {
        String type = existing != null ? resolveTypeName(existing) : typeBox.getValue();
        boolean unlimited = "UNLIMITED".equals(type);

        switch (type) {
            case "PREPAID" -> {
                extra1Label.setText("Бонус при поповненні, %");
                extra1Field.setPromptText("20");
                if (existing == null) extra1Field.setText("20");
            }
            case "POSTPAID" -> {
                extra1Label.setText("Тривалість контракту, міс.");
                extra1Field.setPromptText("12");
                if (existing == null) extra1Field.setText("12");
            }
            case "UNLIMITED" -> {
                extra1Label.setText("Поріг Fair Use, ГБ");
                extra1Field.setPromptText("50");
                extra2Label.setText("Швидкість після FUP, Мбіт/с");
                extra2Field.setPromptText("1");
                if (existing == null) {
                    extra1Field.setText("50");
                    extra2Field.setText("1");
                }
            }
        }
        extra2Label.setVisible(unlimited);
        extra2Label.setManaged(unlimited);
        extra2Field.setVisible(unlimited);
        extra2Field.setManaged(unlimited);
    }

    private void populateFields() {
        nameField.setText(existing.getName());
        feeField.setText(String.valueOf(existing.getMonthlyFee()));
        clientsField.setText(String.valueOf(existing.getClients()));
        minutesField.setText(String.valueOf(existing.getMinutes()));
        dataField.setText(String.valueOf(existing.getDataGb()));
        smsField.setText(String.valueOf(existing.getSms()));
        networkBox.setValue(existing.getNetwork());

        if (existing instanceof PrepaidTariff p)
            extra1Field.setText(String.valueOf(p.getTopUpBonusPercent()));
        else if (existing instanceof PostpaidTariff p)
            extra1Field.setText(String.valueOf(p.getContractMonths()));
        else if (existing instanceof UnlimitedTariff u) {
            extra1Field.setText(String.valueOf(u.getFairUseGb()));
            extra2Field.setText(String.valueOf(u.getThrottleMbps()));
        }
    }

    private boolean validate() {
        try {
            if (nameField.getText().isBlank()) throw new IllegalArgumentException("Назва порожня");
            double fee = Double.parseDouble(feeField.getText());
            if (fee < 0) throw new IllegalArgumentException("Місячна плата не може бути від'ємною");
            
            int clients = Integer.parseInt(clientsField.getText());
            if (clients < 0) throw new IllegalArgumentException("Кількість клієнтів не може бути від'ємною");
            
            int minutes = Integer.parseInt(minutesField.getText());
            if (minutes < 0) throw new IllegalArgumentException("Кількість хвилин не може бути від'ємною");
            
            double data = Double.parseDouble(dataField.getText());
            if (data < 0) throw new IllegalArgumentException("Об'єм інтернету не може бути від'ємним");
            
            int sms = Integer.parseInt(smsField.getText());
            if (sms < 0) throw new IllegalArgumentException("Кількість SMS не може бути від'ємною");
            
            double extra1 = Double.parseDouble(extra1Field.getText());
            if (extra1 < 0) throw new IllegalArgumentException("Параметр тарифу не може бути від'ємним");
            
            String type = existing != null ? resolveTypeName(existing) : typeBox.getValue();
            if ("POSTPAID".equals(type)) {
                if (extra1 < 1) throw new IllegalArgumentException("Тривалість контракту повинна бути щонайменше 1 міс.");
            } else if ("UNLIMITED".equals(type)) {
                int extra2 = Integer.parseInt(extra2Field.getText());
                if (extra2 < 1) throw new IllegalArgumentException("Швидкість після FUP повинна бути щонайменше 1 Мбіт/с");
            }
            return true;
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Некоректні дані: введіть числове значення у відповідні поля", ButtonType.OK);
            alert.setHeaderText(null);
            alert.getDialogPane().getStylesheets().add(
                    getClass().getResource("/ua/lviv/tariffs/ui/styles.css").toExternalForm());
            alert.showAndWait();
            return false;
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Некоректні дані: " + e.getMessage(), ButtonType.OK);
            alert.setHeaderText(null);
            alert.getDialogPane().getStylesheets().add(
                    getClass().getResource("/ua/lviv/tariffs/ui/styles.css").toExternalForm());
            alert.showAndWait();
            return false;
        }
    }

    private Tariff buildTariff() {
        String name    = nameField.getText().trim();
        double fee     = Double.parseDouble(feeField.getText());
        int clients    = Integer.parseInt(clientsField.getText());
        int minutes    = Integer.parseInt(minutesField.getText());
        double dataGb  = Double.parseDouble(dataField.getText());
        int sms        = Integer.parseInt(smsField.getText());
        NetworkType net = networkBox.getValue();

        if (existing instanceof PrepaidTariff p) {
            p.setName(name); p.setMonthlyFee(fee); p.setClients(clients);
            p.setMinutes(minutes); p.setDataGb(dataGb); p.setSms(sms); p.setNetwork(net);
            p.setTopUpBonusPercent((int) Double.parseDouble(extra1Field.getText()));
            return p;
        } else if (existing instanceof PostpaidTariff p) {
            p.setName(name); p.setMonthlyFee(fee); p.setClients(clients);
            p.setMinutes(minutes); p.setDataGb(dataGb); p.setSms(sms); p.setNetwork(net);
            p.setContractMonths(Integer.parseInt(extra1Field.getText()));
            return p;
        } else if (existing instanceof UnlimitedTariff u) {
            u.setName(name); u.setMonthlyFee(fee); u.setClients(clients);
            u.setMinutes(minutes); u.setDataGb(dataGb); u.setSms(sms); u.setNetwork(net);
            u.setFairUseGb(Double.parseDouble(extra1Field.getText()));
            u.setThrottleMbps(Integer.parseInt(extra2Field.getText()));
            return u;
        }

        String type = typeBox.getValue();
        return switch (type) {
            case "PREPAID" -> new PrepaidTariff(name, fee, clients, minutes, dataGb, sms,
                    net, (int) Double.parseDouble(extra1Field.getText()));
            case "POSTPAID" -> new PostpaidTariff(name, fee, clients, minutes, dataGb, sms,
                    net, Integer.parseInt(extra1Field.getText()));
            default -> new UnlimitedTariff(name, fee, clients, minutes, dataGb, sms,
                    net, Double.parseDouble(extra1Field.getText()),
                    Integer.parseInt(extra2Field.getText()));
        };
    }

    private String resolveTypeName(Tariff t) {
        if (t instanceof PrepaidTariff)   return "PREPAID";
        if (t instanceof PostpaidTariff)  return "POSTPAID";
        if (t instanceof UnlimitedTariff) return "UNLIMITED";
        return "UNKNOWN";
    }
}
