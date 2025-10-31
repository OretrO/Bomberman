package fr.univartois.butinfo.ihm.model;

import java.util.Random;

/**
 * Représente un ennemi du jeu.
 */
public class Enemy extends AbstractCharacter {
    /** Nom de l'ennemi (pour l'affichage). */
    private final String name;
    private final Random random = new Random();

    /**
     * Crée un ennemi à la position donnée.
     * @param row Ligne initiale.
     * @param column Colonne initiale.
     * @param name Nom de l'ennemi.
     */
    public Enemy(int row, int column, String name) {
        super(row, column);
        this.name = name;
    }

    /** {@inheritDoc} */
    @Override
    public String getName() {
        return name;
    }

    /**
     * Calcule un déplacement aléatoire valide pour l'ennemi.
     * @param map La carte du jeu.
     * @return Un tableau [nouvelleLigne, nouvelleColonne].
     */
    public int[] getRandomMove(GameMap map) {
        int[][] dirs = {{-1,0},{1,0},{0,-1},{0,1}};
        int[] dir = dirs[random.nextInt(4)];
        int newRow = row + dir[0];
        int newCol = column + dir[1];
        if (map.isOnMap(newRow, newCol) && map.get(newRow, newCol).isEmpty()) {
            return new int[]{newRow, newCol};
        }
        return new int[]{row, column};
    }
}