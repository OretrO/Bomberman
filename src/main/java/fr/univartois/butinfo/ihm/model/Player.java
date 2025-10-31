package fr.univartois.butinfo.ihm.model;

import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Représente le joueur contrôlé par l'utilisateur, avec un inventaire de bombes.
 */
public class Player extends AbstractCharacter {

    /** Inventaire observable de bombes. */
    private final ObservableList<AbstractBomb> bombs = FXCollections.observableArrayList();
    /** Propriété du nombre de bombes restantes. */
    private final IntegerProperty bombCount = new SimpleIntegerProperty();
    private final javafx.beans.property.ObjectProperty<AbstractBomb> currentBomb = new javafx.beans.property.SimpleObjectProperty<>();

    public Player(int row, int column) {
        super(row, column);
        this.health = 3;
        // Remplissage de l'inventaire
        for (int i = 0; i < 5; i++) bombs.add(new NormalBomb());
        for (int i = 0; i < 5; i++) bombs.add(new BigBomb());
        for (int i = 0; i < 5; i++) bombs.add(new VerticalBomb());
        for (int i = 0; i < 5; i++) bombs.add(new HorizontalBomb());
        if (!bombs.isEmpty()) currentBomb.set(bombs.get(0));
        // Liaison du nombre de bombes à la taille de la liste
        bombCount.bind(Bindings.size(bombs));
    }
    public javafx.beans.property.ObjectProperty<AbstractBomb> currentBombProperty() { return currentBomb; }
    public AbstractBomb getCurrentBomb() { return currentBomb.get(); }
    public void setCurrentBomb(AbstractBomb bomb) { currentBomb.set(bomb); }

    /** @return L'inventaire observable de bombes. */
    public ObservableList<AbstractBomb> getBombs() {
        return bombs;
    }

    /**
     * Retire la bombe à l'indice donné de l'inventaire.
     * @param index Indice de la bombe à retirer.
     * @return La bombe retirée.
     */
    public AbstractBomb removeBomb(int index) {
        return bombs.remove(index);
    }

    /** @return Propriété du nombre de bombes restantes. */
    public IntegerProperty bombCountProperty() {
        return bombCount;
    }

    @Override
    public String getName() {
        return "agent";
    }

    public int getCurrentBombIndex() {
        return bombs.indexOf(getCurrentBomb());
    }
}