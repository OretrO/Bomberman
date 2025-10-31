package fr.univartois.butinfo.ihm.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Bombe abstraite du jeu.
 */
public abstract class AbstractBomb {
    protected int row;
    protected int column;
    protected GameMap map;
    protected final BooleanProperty exploded = new SimpleBooleanProperty(false);

    public void setGameMap(GameMap map) { this.map = map; }
    public void setPosition(int row, int column) { this.row = row; this.column = column; }
    public int getRow() { return row; }
    public int getColumn() { return column; }
    public BooleanProperty explodedProperty() { return exploded; }
    public abstract String getName();
    public abstract String getDescription();
    public abstract int getDelay();
    public abstract void explode(BombermanFacade facade);
}