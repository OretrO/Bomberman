package fr.univartois.butinfo.ihm.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente la carte du jeu, composée de tuiles.
 */
public class GameMap {
    /** Hauteur de la carte (nombre de lignes). */
    private int height;
    /** Largeur de la carte (nombre de colonnes). */
    private int width;
    /** Tableau des tuiles de la carte. */
    private Tile[][] tiles;

    /**
     * Construit une carte de dimensions données.
     * @param height Hauteur.
     * @param width Largeur.
     */
    public GameMap(int height, int width) {
        this.height = height;
        this.width = width;
        this.tiles = new Tile[height][width];
        init();
    }

    /**
     * Initialise la carte avec murs, briques et zones libres.
     */
    public void init() {
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                tiles[row][col] = new Tile(row, col);
                if (row == 0 || col == 0 || row == height - 1 || col == width - 1 || (row % 2 == 0 && col % 2 == 0)) {
                    tiles[row][col].setContent(TileContent.SOLID_WALL);
                } else if (Math.random() < 0.3) {
                    tiles[row][col].setContent(TileContent.BRICK_WALL);
                }
            }
        }
        // Libère la zone de départ du joueur
        tiles[1][1].setContent(TileContent.LAWN);
        tiles[1][2].setContent(TileContent.LAWN);
        tiles[2][1].setContent(TileContent.LAWN);
    }

    /** @return La hauteur de la carte. */
    public int getHeight() {
        return height;
    }

    /** @return La largeur de la carte. */
    public int getWidth() {
        return width;
    }

    /**
     * Vérifie si une position est sur la carte.
     * @param row Ligne.
     * @param col Colonne.
     * @return true si la position est valide.
     */
    public boolean isOnMap(int row, int col) {
        return row >= 0 && row < height && col >= 0 && col < width;
    }

    /**
     * Retourne la tuile à la position donnée.
     * @param row Ligne.
     * @param col Colonne.
     * @return La tuile correspondante.
     * @throws IndexOutOfBoundsException si hors carte.
     */
    public Tile get(int row, int col) {
        if (!isOnMap(row, col)) throw new IndexOutOfBoundsException();
        return tiles[row][col];
    }

    /**
     * @return La liste des tuiles vides (sans mur ni personnage).
     */
    public List<Tile> getEmptyTiles() {
        List<Tile> empty = new ArrayList<>();
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                if (tiles[row][col].isEmpty()) {
                    empty.add(tiles[row][col]);
                }
            }
        }
        return empty;
    }
}