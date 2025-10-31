package fr.univartois.butinfo.ihm.model;

/**
 * Enumération des types de contenu d'une tuile.
 */
public enum TileContent {
    /** Herbe (case vide). */
    LAWN("lawn", true, true),
    /** Mur destructible. */
    BRICK_WALL("bricks", false, true),
    /** Mur indestructible. */
    SOLID_WALL("wall", false, false);

    /** Nom du contenu (pour l'affichage). */
    private final String name;
    /** Indique si la case est vide. */
    private final boolean empty;
    /** Indique si le bloc est destructible par une explosion. */
    private final boolean destroyableByExplosion;

    /**
     * Construit un type de contenu.
     * @param name Nom.
     * @param empty Si la case est vide.
     * @param destroyableByExplosion Si le bloc est destructible.
     */
    TileContent(String name, boolean empty, boolean destroyableByExplosion) {
        this.name = name;
        this.empty = empty;
        this.destroyableByExplosion = destroyableByExplosion;
    }

    /** @return Le nom du contenu. */
    public String getName() { return name; }

    /** @return true si la case est vide. */
    public boolean isEmpty() { return empty; }

    /** @return true si le bloc est destructible par une explosion. */
    public boolean isDestroyableByExplosion() { return destroyableByExplosion; }
}