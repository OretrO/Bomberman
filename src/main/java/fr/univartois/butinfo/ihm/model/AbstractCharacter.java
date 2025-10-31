package fr.univartois.butinfo.ihm.model;

/**
 * Classe abstraite représentant un personnage du jeu (joueur ou ennemi).
 */
public abstract class AbstractCharacter {
    /** Ligne actuelle du personnage sur la carte. */
    protected int row;
    /** Colonne actuelle du personnage sur la carte. */
    protected int column;
    /** Points de vie du personnage. */
    protected int health = 1;

    /**
     * Construit un personnage à la position donnée.
     * @param row Ligne initiale.
     * @param column Colonne initiale.
     */
    public AbstractCharacter(int row, int column) {
        this.row = row;
        this.column = column;
    }

    /** @return La ligne actuelle du personnage. */
    public int getRow() { return row; }

    /** @return La colonne actuelle du personnage. */
    public int getColumn() { return column; }

    /** @return Les points de vie du personnage. */
    public int getHealth() { return health; }

    /**
     * Modifie la position du personnage.
     * @param row Nouvelle ligne.
     * @param column Nouvelle colonne.
     */
    public void setPosition(int row, int column) {
        this.row = row;
        this.column = column;
    }

    /** Incrémente les points de vie. */
    public void incHealth() { health++; }

    /** Décrémente les points de vie (minimum 0). */
    public void decHealth() { if (health > 0) health--; }

    /** @return Le nom du personnage (pour l'affichage). */
    public abstract String getName();
}