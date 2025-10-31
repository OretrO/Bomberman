package fr.univartois.butinfo.ihm.controller;

import fr.univartois.butinfo.ihm.model.*;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public class InventoryController {
    @FXML private ListView<AbstractBomb> bombListView;
    @FXML private ImageView bombImage;
    @FXML private Label bombName, bombDescription;
    private Parent mainRoot;
    private Scene mainScene;
    private BombermanFacade facade;
    private Stage stage;

    public void setMainScene(Scene scene) { this.mainScene = scene; }
    public void setFacade(BombermanFacade facade) { this.facade = facade; }
    public void setStage(Stage stage) { this.stage = stage; }
    public void setMainRoot(Parent root) {
        this.mainRoot = root;
    }
    public void setBombs(ObservableList<AbstractBomb> bombs) {
        bombListView.getSelectionModel().selectFirst();
        bombListView.setFocusTraversable(true);
        Platform.runLater(() -> bombListView.requestFocus());
        bombListView.setItems(bombs);
        bombListView.setCellFactory(list -> new ListCell<>() {
            private final ImageView imageView = new ImageView();
            @Override
            protected void updateItem(AbstractBomb bomb, boolean empty) {
                super.updateItem(bomb, empty);
                if (empty || bomb == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    var is = getClass().getResourceAsStream(
                            "/fr/univartois/butinfo/ihm/images/" + bomb.getName() + ".png"
                    );
                    if (is != null) {
                        imageView.setImage(new javafx.scene.image.Image(is));
                    } else {
                        imageView.setImage(null);
                    }
                    imageView.setFitWidth(32);
                    imageView.setFitHeight(32);
                    setText(bomb.getName());
                    setGraphic(imageView);
                }
            }
        });
        bombListView.getSelectionModel().selectedItemProperty().addListener((obs, old, bomb) -> {
            if (bomb != null) {
                var is = getClass().getResourceAsStream(
                        "/fr/univartois/butinfo/ihm/images/" + bomb.getName() + ".png"
                );
                if (is != null) {
                    bombImage.setImage(new javafx.scene.image.Image(is));
                } else {
                    bombImage.setImage(null);
                }
                bombName.setText(bomb.getName());
                bombDescription.setText(bomb.getDescription());
            }
        });
    }

    @FXML
    public void onCancel() {
        mainScene.setRoot(mainRoot);
        BombermanController mainController = (BombermanController) mainScene.getUserData();
        if (mainController != null) {
            mainController.requestGameGridFocus();
        }
    }

    @FXML
    public void onValidate() {
        AbstractBomb selected = bombListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            facade.getPlayer().setCurrentBomb(selected);
        }
        mainScene.setRoot(mainRoot);
        BombermanController mainController = (BombermanController) mainScene.getUserData();
        if (mainController != null) {
            mainController.requestGameGridFocus();
        }
    }
}