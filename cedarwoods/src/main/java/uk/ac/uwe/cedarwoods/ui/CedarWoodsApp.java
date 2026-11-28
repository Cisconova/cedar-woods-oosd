package uk.ac.uwe.cedarwoods.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import uk.ac.uwe.cedarwoods.model.AccommodationService;
import uk.ac.uwe.cedarwoods.model.SiteFactory;

/** Entry point: builds the site model and opens the main window. */
public class CedarWoodsApp extends Application {

    @Override
    public void start(Stage stage) {
        AccommodationService site = SiteFactory.createCedarWoods();
        MainView view = new MainView(site);

        Scene scene = new Scene(view.getRoot(), 1180, 820);
        var css = CedarWoodsApp.class.getResource("cedarwoods.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        stage.setTitle("Cedar Woods Accommodation System");
        stage.setMinWidth(1000);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
