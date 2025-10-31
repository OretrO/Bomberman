package fr.univartois.butinfo.ihm.controller;

import fr.univartois.butinfo.ihm.model.*;
import fr.univartois.butinfo.ihm.controller.InventoryController;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class BombermanController implements Initializable, IBombermanController {

    @FXML
    private GridPane gameGrid;
    @FXML
    private Label lifeLabel, bombLabel, enemyLabel;
    @FXML
    private ImageView lifeIcon;
    @FXML
    private ImageView currentBombIcon;


    private BombermanFacade facade;
    private Scene scene;
    private final Map<AbstractCharacter, ImageView> characterViews = new HashMap<>();
    private final Map<AbstractBomb, ImageView> bombViews = new HashMap<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (lifeIcon != null) {
            System.out.println("currentBombIcon = " + currentBombIcon);
            lifeIcon.setImage(loadImage("/fr/univartois/butinfo/ihm/images/heart.png", 32, 32));
        }
    }

    @Override
    public void initMap(GameMap map) {
        Platform.runLater(() -> {
            gameGrid.getChildren().clear();
            characterViews.clear();
            bombViews.clear();
            for (int row = 0; row < map.getHeight(); row++) {
                for (int col = 0; col < map.getWidth(); col++) {
                    Tile tile = map.get(row, col);
                    StackPane tileContainer = new StackPane();
                    tileContainer.setPrefSize(48, 48);
                    ImageView tileView = new ImageView(loadImage("/fr/univartois/butinfo/ihm/images/" +
                            tile.getContent().getName() + ".png", 48, 48));
                    tileContainer.getChildren().add(tileView);
                    gameGrid.add(tileContainer, col, row);
                }
            }
        });
    }

    @Override
    public void bindCharacter(AbstractCharacter character) {
        Platform.runLater(() -> {
            ImageView view = new ImageView(loadImage("/fr/univartois/butinfo/ihm/images/" +
                    character.getName() + ".png", 48, 48));
            view.setFitWidth(48);
            view.setFitHeight(48);
            characterViews.put(character, view);
            StackPane container = getTileContainer(character.getRow(), character.getColumn());
            if (container != null) {
                container.getChildren().add(view);
            }
        });
    }

    @Override
    public void bindBomb(AbstractBomb bomb) {
        Platform.runLater(() -> {
            ImageView view = new ImageView(loadImage("/fr/univartois/butinfo/ihm/images/" +
                    bomb.getName() + ".png", 48, 48));
            view.setFitWidth(48);
            view.setFitHeight(48);
            bombViews.put(bomb, view);
            StackPane container = getTileContainer(bomb.getRow(), bomb.getColumn());
            if (container != null) {
                container.getChildren().add(view);
            }
            // Retirer l'affichage quand la bombe explose
            bomb.explodedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                    Platform.runLater(() -> {
                        if (view.getParent() instanceof StackPane) {
                            ((StackPane) view.getParent()).getChildren().remove(view);
                        }
                    });
                }
            });
        });
    }

    @Override
    public void removeBombView(AbstractBomb bomb) {
        Platform.runLater(() -> {
            ImageView view = bombViews.remove(bomb);
            if (view != null && view.getParent() instanceof StackPane) {
                ((StackPane) view.getParent()).getChildren().remove(view);
            }
        });
    }

    @Override
    public void showExplosion(List<Tile> tiles) {
        Platform.runLater(() -> {
            for (Tile tile : tiles) {
                StackPane container = getTileContainer(tile.getRow(), tile.getColumn());
                if (container != null) {
                    ImageView explosion = new ImageView(loadImage("/fr/univartois/butinfo/ihm/images/explosion.png", 48, 48));
                    explosion.setFitWidth(48);
                    explosion.setFitHeight(48);
                    container.getChildren().add(explosion);
                    refreshTileView(tile.getRow(), tile.getColumn(), tile.getContent());
                    new javafx.animation.Timeline(
                            new javafx.animation.KeyFrame(javafx.util.Duration.seconds(0.5),
                                    e -> container.getChildren().remove(explosion))
                    ).play();
                }
            }
        });
    }

    @Override
    public void updateEnemyCount(int count) {
        Platform.runLater(() -> enemyLabel.setText(String.valueOf(count)));
    }

    @Override
    public void updateLife(int life) {
        Platform.runLater(() -> lifeLabel.setText(String.valueOf(life)));
    }

    @Override
    public void showGameOver() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Vous avez perdu !", ButtonType.OK);
            alert.setHeaderText("Game Over");
            alert.showAndWait();
        });
    }

    @Override
    public void showVictory() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Bravo, vous avez gagné !", ButtonType.OK);
            alert.setHeaderText("Victoire !");
            ButtonType replay = new ButtonType("Rejouer");
            alert.getButtonTypes().setAll(replay, ButtonType.CLOSE);
            alert.showAndWait().ifPresent(type -> {
                if (type == replay) {
                    if (facade != null) {
                        facade.startGame(facade.getMap().getHeight(), facade.getMap().getWidth());
                    }
                }
            });
        });
    }

    @Override
    public void showMessage(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
            alert.setHeaderText(null);
            alert.showAndWait();
        });
    }

    @Override
    public void setFacade(BombermanFacade facade) {
        System.out.println("setFacade appelé");
        this.facade = facade;
        if (facade != null && facade.getPlayer() != null) {
            System.out.println("currentBomb = " + facade.getPlayer().getCurrentBomb());
            facade.getPlayer().currentBombProperty().addListener((obs, old, bomb) -> {
                if (bomb != null && currentBombIcon != null) {
                    System.out.println("Chargement image: /fr/univartois/butinfo/ihm/images/" + bomb.getName() + ".png");
                    var is = getClass().getResourceAsStream(
                            "/fr/univartois/butinfo/ihm/images/" + bomb.getName() + ".png"
                    );
                    if (is != null) {
                        currentBombIcon.setImage(new javafx.scene.image.Image(is));
                    } else {
                        currentBombIcon.setImage(null);
                    }
                }
            });
            // Initialisation de l’icône au démarrage
            var bomb = facade.getPlayer().getCurrentBomb();
            if (bomb != null && currentBombIcon != null) {
                System.out.println("Chargement image: /fr/univartois/butinfo/ihm/images/" + bomb.getName() + ".png");
                var is = getClass().getResourceAsStream(
                        "/fr/univartois/butinfo/ihm/images/" + bomb.getName() + ".png"
                );
                if (is != null) {
                    currentBombIcon.setImage(new javafx.scene.image.Image(is));
                } else {
                    currentBombIcon.setImage(null);
                }
            }
        } else {
            System.out.println("Le joueur n'est pas encore initialisé dans la facade.");
        }
    }


    public void setScene(Scene scene) {
        this.scene = scene;
        scene.setUserData(this); // Pour retrouver le contrôleur depuis InventoryController
        setupKeyControls();
    }

    private void setupKeyControls() {
        if (scene != null) {
            scene.setOnKeyPressed(event -> {
                switch (event.getCode()) {
                    case UP, Z -> { facade.movePlayerUp(); event.consume(); }
                    case DOWN, S -> { facade.movePlayerDown(); event.consume(); }
                    case LEFT, Q -> { facade.movePlayerLeft(); event.consume(); }
                    case RIGHT, D -> { facade.movePlayerRight(); event.consume(); }
                    case SPACE -> { facade.placeBomb(); event.consume(); }
                    default -> { }
                }
            });
        }
    }

    public GridPane getGameGrid() {
        return gameGrid;
    }

    private StackPane getTileContainer(int row, int col) {
        for (javafx.scene.Node node : gameGrid.getChildren()) {
            if (GridPane.getRowIndex(node) == row && GridPane.getColumnIndex(node) == col) {
                return (StackPane) node;
            }
        }
        return null;
    }

    private Image loadImage(String path, int w, int h) {
        try {
            Image img = new Image(getClass().getResourceAsStream(path), w, h, true, true);
            return img;
        } catch (Exception e) {
            return null;
        }
    }

    @FXML
    public void onRestart() {
        if (facade != null) {
            facade.startGame(facade.getMap().getHeight(), facade.getMap().getWidth());
        }
    }

    @FXML
    public void onInventory() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fr/univartois/butinfo/ihm/Inventory-view.fxml"));
            Parent root = loader.load();
            InventoryController invController = loader.getController();
            invController.setMainScene(scene);
            invController.setFacade(facade);
            invController.setStage((Stage) scene.getWindow());
            invController.setBombs(facade.getPlayer().getBombs());
            invController.setMainRoot(scene.getRoot());
            scene.setRoot(root);
        } catch (IOException e) {
            showMessage("Erreur lors de l'ouverture de l'inventaire.");
        }
    }
    public void requestGameGridFocus() {
        if (gameGrid != null) {
            javafx.application.Platform.runLater(() -> gameGrid.requestFocus());
        }
    }

    @Override
    public void moveCharacterView(AbstractCharacter character, int newRow, int newCol) {
        Platform.runLater(() -> {
            ImageView view = characterViews.get(character);
            if (view != null) {
                for (javafx.scene.Node node : gameGrid.getChildren()) {
                    StackPane container = (StackPane) node;
                    container.getChildren().remove(view);
                }
                StackPane newContainer = getTileContainer(newRow, newCol);
                if (newContainer != null) {
                    newContainer.getChildren().add(view);
                }
            }
        });
    }

    @Override
    public void refreshTileView(int row, int col, TileContent content) {
        Platform.runLater(() -> {
            StackPane container = getTileContainer(row, col);
            if (container != null) {
                if (!container.getChildren().isEmpty() && container.getChildren().get(0) instanceof ImageView tileView) {
                    tileView.setImage(loadImage("/fr/univartois/butinfo/ihm/images/" + content.getName() + ".png", 48, 48));
                }
            }
        });
    }

    @Override
    public void removeCharacterView(AbstractCharacter character) {
        Platform.runLater(() -> {
            ImageView view = characterViews.remove(character);
            if (view != null && view.getParent() instanceof StackPane) {
                ((StackPane) view.getParent()).getChildren().remove(view);
            }
        });
    }

    @Override
    public void bindBombCount(Player player) {
        bombLabel.textProperty().bind(player.bombCountProperty().asString());
    }
}