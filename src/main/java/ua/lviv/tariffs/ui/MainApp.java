package ua.lviv.tariffs.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ua.lviv.tariffs.db.DatabaseManager;
import ua.lviv.tariffs.db.TariffDao;
import ua.lviv.tariffs.repository.TariffRepository;
import ua.lviv.tariffs.util.LoggerUtil;
import ua.lviv.tariffs.util.Generated;

@Generated
public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        LoggerUtil.appStarted();

        TariffDao dao = new TariffDao(DatabaseManager.getInstance().getConnection());
        TariffRepository repository = new TariffRepository(dao);

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ua/lviv/tariffs/ui/main.fxml"));
        Parent root = loader.load();

        MainController controller = loader.getController();
        controller.init(repository);

        stage.setTitle("Mobile Tariff Manager");
        stage.setScene(new Scene(root, 1100, 660));
        stage.setMinWidth(920);
        stage.setMinHeight(520);
        stage.setOnCloseRequest(e -> {
            DatabaseManager.getInstance().close();
            LoggerUtil.appFinished();
        });
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
