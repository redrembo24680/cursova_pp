package ua.lpnu.homeappliances;

import javafx.application.Application;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.homeappliances.dao.DatabaseManager;
import ua.lpnu.homeappliances.dao.JdbcApplianceRepository;
import ua.lpnu.homeappliances.dao.JdbcApartmentConfigRepository;
import ua.lpnu.homeappliances.service.ApartmentService;
import ua.lpnu.homeappliances.service.PowerAnalysisService;
import ua.lpnu.homeappliances.ui.MainWindow;
import ua.lpnu.homeappliances.util.SmtpEmailNotifier;

import ua.lpnu.homeappliances.util.Generated;

/**
 * Application entry point.
 */
@Generated
public class App extends Application {

    private static final Logger logger = LogManager.getLogger(App.class);

    @Override
    public void start(Stage primaryStage) {
        try {

            logger.info("Home Appliances application starting");
            DatabaseManager db = DatabaseManager.getInstance();

            JdbcApplianceRepository applianceRepo   = new JdbcApplianceRepository(db.getConnection());
            JdbcApartmentConfigRepository configRepo = new JdbcApartmentConfigRepository(db.getConnection());

            ApartmentService    service         = new ApartmentService(applianceRepo, configRepo);
            PowerAnalysisService analysisService = new PowerAnalysisService(applianceRepo);

            MainWindow mainWindow = new MainWindow(service, analysisService);

            SmtpEmailNotifier.sendCriticalAlert(
                    "HomeAppliances: Тестове SMTP-повідомлення",
                    "Це тестове повідомлення SMTP для перевірки доставки пошти при запуску додатку."
            );

            mainWindow.show(primaryStage);
        } catch (Exception e) {
            logger.fatal("Application startup failed", e);
            SmtpEmailNotifier.sendCriticalAlert(
                    "HomeAppliances: Критичний збій при запуску",
                    e.getMessage()
            );
            throw e;
        }
    }

    @Override
    public void stop() {
        DatabaseManager.getInstance().close();
        logger.info("Home Appliances application stopped");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
