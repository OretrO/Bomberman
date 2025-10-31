package fr.univartois.butinfo.ihm.model;

public class VerticalBomb extends AbstractBomb {
    @Override
    public String getName() { return "column-bomb"; }
    @Override
    public String getDescription() { return "Explosion verticale."; }
    @Override
    public int getDelay() { return 2; }
    @Override
    public void explode(BombermanFacade facade) {
        GameMap map = this.map;
        for (int r = 0; r < map.getHeight(); r++) {
            facade.explode(r, column, 0);
        }
        exploded.set(true);
    }
}