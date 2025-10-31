/**
 * Ce logiciel est distribué à des fins éducatives.
 *
 * Il est fourni "tel quel", sans garantie d'aucune sorte, explicite
 * ou implicite, notamment sans garantie de qualité marchande, d'adéquation
 * à un usage particulier et d'absence de contrefaçon.
 * En aucun cas, les auteurs ou titulaires du droit d'auteur ne seront
 * responsables de tout dommage, réclamation ou autre responsabilité, que ce
 * soit dans le cadre d'un contrat, d'un délit ou autre, en provenance de,
 * consécutif à ou en relation avec le logiciel ou son utilisation, ou avec
 * d'autres éléments du logiciel.
 *
 * (c) 2022-2025 Romain Wallon - Université d'Artois.
 * Tous droits réservés.
 */

package fr.univartois.butinfo.ihm;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class BombermanApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Bomberman-view.fxml"));
        Parent viewContent = fxmlLoader.load();
        fr.univartois.butinfo.ihm.controller.BombermanController controller = fxmlLoader.getController();

        Scene scene = new Scene(viewContent, 620, 650);
        stage.setScene(scene);
        stage.setTitle("Bomberman");
        stage.show();

        // Initialisation du modèle et du contrôleur
        fr.univartois.butinfo.ihm.model.BombermanFacade facade = new fr.univartois.butinfo.ihm.model.BombermanFacade();
        facade.setController(controller);
        facade.startGame(11, 13); // hauteur, largeur
        controller.setFacade(facade);
        controller.setScene(scene);
        controller.getGameGrid().requestFocus();
    }

    public static void main(String[] args) {
        launch();
    }

}
