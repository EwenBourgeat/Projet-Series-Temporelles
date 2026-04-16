package fr.serietemporelles.interface_graphique;

import javafx.application.Application;
import javafx.stage.Stage;

// Point d'entree JavaFX
public class ApplicationPrincipale extends Application {

    @Override
    public void start(Stage stage) {
        FenetrePrincipale fenetre = new FenetrePrincipale(stage);
        fenetre.afficher();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
