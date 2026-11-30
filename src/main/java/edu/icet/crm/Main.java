package edu.icet.crm;

import edu.icet.crm.dao.util.HibernateUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class Main extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        try {
            HibernateUtil.initialize();
        } catch (RuntimeException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Could not start the database connection. Check MySQL and the POS_DB_* settings in the README.")
                    .showAndWait();
            return;
        }

        stage.setTitle("Electronics Repair Service Center");
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/view/LoginView.fxml"))));
        stage.centerOnScreen();
        stage.show();
    }

    @Override
    public void stop() {
        HibernateUtil.close();
    }
}
